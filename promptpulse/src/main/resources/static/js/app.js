const API = {
    engineers: "/api/engineers",
    models: "/api/models",
    usages: "/api/usages",
    quota: (id) => `/api/engineers/${id}/quota`,
    ask: "/api/ai/ask",
    stream: (q, conv) =>
        `/api/ai/stream?question=${encodeURIComponent(q)}&conversationId=${encodeURIComponent(conv)}`
};

/* ---------- Small helpers ---------- */

function toast(message, kind = "") {
    const el = document.getElementById("toast");
    el.textContent = message;
    el.className = `toast show ${kind}`;
    clearTimeout(toast._t);
    toast._t = setTimeout(() => (el.className = "toast"), 3200);
}

async function fetchJSON(url, options = {}) {
    const res = await fetch(url, options);
    const text = await res.text();
    let data = null;
    try { data = text ? JSON.parse(text) : null; } catch { data = text; }

    if (!res.ok) {
        // GlobalExceptionHandler returns { "error": "..." }
        const msg = (data && data.error) || `HTTP ${res.status}`;
        throw new Error(msg);
    }
    return data;
}

/* ---------- Tabs ---------- */

document.querySelectorAll(".tab").forEach(btn => {
    btn.addEventListener("click", () => {
        document.querySelectorAll(".tab").forEach(b => b.classList.remove("active"));
        document.querySelectorAll(".panel").forEach(p => p.classList.remove("active"));
        btn.classList.add("active");
        document.getElementById(`tab-${btn.dataset.tab}`).classList.add("active");
    });
});

/* DASHBOARD */

async function loadEngineersAndQuotas() {
    const grid = document.getElementById("engineers-grid");
    grid.innerHTML = `<p class="muted">Loading engineers…</p>`;

    try {
        const engineers = await fetchJSON(API.engineers);
        if (!engineers.length) {
            grid.innerHTML = `<p class="muted">No engineers found. Insert sample data first.</p>`;
            return;
        }

        // Fetch all quotas in parallel
        const quotas = await Promise.all(
            engineers.map(e =>
                fetchJSON(API.quota(e.id)).catch(() => null)
            )
        );

        grid.innerHTML = "";
        engineers.forEach((e, i) => {
            const q = quotas[i];
            grid.appendChild(buildQuotaCard(e, q));
        });
    } catch (err) {
        grid.innerHTML = `<p class="msg err">Failed to load engineers: ${escapeHtml(err.message)}</p>`;
    }
}

function buildQuotaCard(engineer, quota) {
    const card = document.createElement("div");
    card.className = "quota-card";

    const consumed = quota ? quota.consumedTokens : 0;
    const limit = quota ? quota.monthlyTokenLimit : engineer.monthlyTokenLimit;
    const pct = quota ? quota.usagePercentage : 0;
    const status = quota ? quota.status : "Normal";

    const barClass =
        status === "Quota reached" ? "reached" :
        status === "Near limit" ? "near" : "";

    const badgeClass =
        status === "Quota reached" ? "danger" :
        status === "Near limit" ? "warn" : "ok";

    card.innerHTML = `
        <div class="name">${escapeHtml(engineer.fullName)}</div>
        <div class="team">${escapeHtml(engineer.team)}
            ${engineer.active ? "" : ' · <span class="badge inactive">inactive</span>'}
        </div>
        <div class="quota-bar ${barClass}">
            <span style="width:${Math.min(pct, 100)}%"></span>
        </div>
        <div class="quota-meta">
            <span>${formatNum(consumed)} / ${formatNum(limit)} tokens</span>
            <span class="badge ${badgeClass}">${escapeHtml(status)}</span>
        </div>
        <div class="quota-meta" style="margin-top:.3rem;">
            <span>${pct.toFixed(1)}%</span>
            <span>${formatNum(Math.max(limit - consumed, 0))} remaining</span>
        </div>
    `;
    return card;
}

async function loadModels() {
    const tbody = document.querySelector("#models-table tbody");
    tbody.innerHTML = `<tr><td colspan="4" class="muted">Loading…</td></tr>`;
    try {
        const models = await fetchJSON(API.models);
        if (!models.length) {
            tbody.innerHTML = `<tr><td colspan="4" class="muted">No models found.</td></tr>`;
            return;
        }
        tbody.innerHTML = models.map(m => `
            <tr>
                <td>${m.id}</td>
                <td>${escapeHtml(m.provider)}</td>
                <td>${escapeHtml(m.modelName)}</td>
                <td>${m.active
                    ? '<span class="badge ok">active</span>'
                    : '<span class="badge inactive">inactive</span>'}</td>
            </tr>
        `).join("");
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="4" class="msg err">${escapeHtml(err.message)}</td></tr>`;
    }
}

/* USAGE */

async function loadUsageFormOptions() {
    const engineerSelect = document.querySelector('#usage-form select[name="engineerId"]');
    const modelSelect = document.querySelector('#usage-form select[name="modelId"]');
    const quotaSelect = document.getElementById("quota-engineer");

    try {
        const [engineers, models] = await Promise.all([
            fetchJSON(API.engineers),
            fetchJSON(API.models)
        ]);

        engineerSelect.innerHTML = engineers.map(e =>
            `<option value="${e.id}">${escapeHtml(e.fullName)} (${escapeHtml(e.team)})</option>`
        ).join("");
        quotaSelect.innerHTML = engineers.map(e =>
            `<option value="${e.id}">${escapeHtml(e.fullName)}</option>`
        ).join("");

        modelSelect.innerHTML = models.map(m =>
            `<option value="${m.id}">${escapeHtml(m.provider)} · ${escapeHtml(m.modelName)}</option>`
        ).join("");
    } catch (err) {
        toast(`Failed to load form options: ${err.message}`, "err");
    }
}

document.getElementById("usage-form").addEventListener("submit", async (ev) => {
    ev.preventDefault();
    const form = ev.target;
    const msg = document.getElementById("usage-form-msg");

    const payload = {
        engineerId: Number(form.engineerId.value),
        modelId: Number(form.modelId.value),
        inputTokens: Number(form.inputTokens.value),
        outputTokens: Number(form.outputTokens.value),
        purpose: form.purpose.value.trim()
    };

    if (!payload.purpose) {
        msg.textContent = "Purpose is required.";
        msg.className = "msg err";
        return;
    }

    msg.textContent = "Saving…";
    msg.className = "msg";

    try {
        const created = await fetchJSON(API.usages, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        msg.textContent = `✓ Usage #${created.id} recorded.`;
        msg.className = "msg ok";
        toast(`Usage recorded for ${created.engineerName}`, "ok");
        form.reset();
        await Promise.all([loadUsages(), loadEngineersAndQuotas()]);
    } catch (err) {
        msg.textContent = `✗ ${err.message}`;
        msg.className = "msg err";
    }
});

async function loadUsages() {
    const tbody = document.querySelector("#usages-table tbody");
    tbody.innerHTML = `<tr><td colspan="7" class="muted">Loading…</td></tr>`;
    try {
        const usages = await fetchJSON(API.usages);
        if (!usages.length) {
            tbody.innerHTML = `<tr><td colspan="7" class="muted">No usage records yet.</td></tr>`;
            return;
        }
        // newest first
        usages.sort((a, b) => new Date(b.usedAt) - new Date(a.usedAt));
        tbody.innerHTML = usages.map(u => `
            <tr>
                <td>${u.id}</td>
                <td>${escapeHtml(u.engineerName)}</td>
                <td>${escapeHtml(u.modelName)}</td>
                <td>${formatNum(u.inputTokens)}</td>
                <td>${formatNum(u.outputTokens)}</td>
                <td>${escapeHtml(u.purpose)}</td>
                <td>${formatDate(u.usedAt)}</td>
            </tr>
        `).join("");
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="7" class="msg err">${escapeHtml(err.message)}</td></tr>`;
    }
}

/* ASSISTANT */

const answerBox = document.getElementById("ai-answer");

document.getElementById("ai-ask").addEventListener("click", async () => {
    const question = document.getElementById("ai-question").value.trim();
    const conversationId = document.getElementById("conversationId").value.trim();
    if (!question) return toast("Type a question first.", "err");

    answerBox.innerHTML = `<span class="muted">Thinking…</span>`;

    try {
        const res = await fetchJSON(API.ask, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ question, conversationId })
        });
        answerBox.textContent = res.answer || "(empty answer)";
    } catch (err) {
        answerBox.innerHTML = `<span class="msg err">${escapeHtml(err.message)}</span>`;
    }
});

/* Streaming via fetch + ReadableStream (avoids EventSource limits) */
document.getElementById("ai-stream").addEventListener("click", async () => {
    const question = document.getElementById("ai-question").value.trim();
    const conversationId = document.getElementById("conversationId").value.trim();
    if (!question) return toast("Type a question first.", "err");

    answerBox.innerHTML = "";
    try {
        const res = await fetch(API.stream(question, conversationId));
        if (!res.ok || !res.body) {
            throw new Error(`HTTP ${res.status}`);
        }

        const reader = res.body.getReader();
        const decoder = new TextDecoder();
        let buffer = "";

        while (true) {
            const { value, done } = await reader.read();
            if (done) break;
            buffer += decoder.decode(value, { stream: true });

            // SSE frames separated by \n\n; each line may be "data: ..."
            const frames = buffer.split("\n\n");
            buffer = frames.pop(); // keep incomplete
            for (const frame of frames) {
                for (const line of frame.split("\n")) {
                    if (line.startsWith("data:")) {
                        // Remove only the optional single space after "data:"
                        const chunk = line.startsWith("data: ")
                            ? line.slice(6)
                            : line.slice(5);

                        if (chunk.length > 0) {
                            answerBox.textContent += chunk;
                            answerBox.scrollTop = answerBox.scrollHeight;
                        }
                    }
                }
            }
        }
    } catch (err) {
        answerBox.innerHTML = `<span class="msg err">Stream failed: ${escapeHtml(err.message)}</span>`;
    }
});

document.getElementById("ai-clear").addEventListener("click", () => {
    answerBox.innerHTML = `<span class="muted">No answer yet.</span>`;
});

document.getElementById("new-conv").addEventListener("click", () => {
    const input = document.getElementById("conversationId");
    input.value = `conv-${Date.now()}`;
    toast(`New conversation: ${input.value}`, "ok");
});

/* Quota reference panel */
document.getElementById("quota-fetch").addEventListener("click", async () => {
    const id = document.getElementById("quota-engineer").value;
    const out = document.getElementById("quota-out");
    out.textContent = "Loading…";
    try {
        const q = await fetchJSON(API.quota(id));
        out.textContent = JSON.stringify(q, null, 2);
    } catch (err) {
        out.textContent = `✗ ${err.message}`;
    }
});

/* Utilities */

function escapeHtml(s) {
    return String(s ?? "").replace(/[&<>"']/g, c => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    }[c]));
}
function formatNum(n) {
    return Number(n ?? 0).toLocaleString();
}
function formatDate(iso) {
    if (!iso) return "";
    const d = new Date(iso);
    if (isNaN(d)) return iso;
    return d.toLocaleString();
}

/* ---------- Refresh buttons ---------- */

document.getElementById("refresh-dashboard").addEventListener("click", () => {
    loadEngineersAndQuotas();
    loadModels();
});
document.getElementById("refresh-usage").addEventListener("click", loadUsages);

/* ---------- Boot ---------- */

window.addEventListener("DOMContentLoaded", () => {
    loadEngineersAndQuotas();
    loadModels();
    loadUsages();
    loadUsageFormOptions();
});