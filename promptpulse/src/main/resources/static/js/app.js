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

let editingEngineerId = null;

function resetEngineerForm() {
    const form = document.getElementById("engineer-form");

    form.reset();
    editingEngineerId = null;

    document.getElementById("engineer-form-title").textContent =
        "Add engineer";

    document.getElementById("engineer-submit-btn").textContent =
        "Create engineer";

    const msg = document.getElementById("engineer-form-msg");
    msg.textContent = "";
    msg.className = "msg";

    form.hidden = true;
}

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

        <div class="form-actions">
            <button
                class="btn secondary small"
                data-action="edit-engineer"
                data-id="${engineer.id}">
                Edit
            </button>

            <button
                class="btn ${engineer.active ? "danger" : "primary"} small"
                data-action="toggle-engineer"
                data-id="${engineer.id}"
                data-active="${engineer.active}">
                ${engineer.active ? "Deactivate" : "Activate"}
            </button>
        </div>
    `;
    return card;
}

// Show the form for creating an engineer
document.getElementById("add-engineer-btn").addEventListener("click", () => {
    resetEngineerForm();

    const form = document.getElementById("engineer-form");
    form.hidden = false;

    document.getElementById("engineer-form-title").textContent =
        "Add engineer";

    form.scrollIntoView({ behavior: "smooth" });
});

// Cancel engineer creation/editing
document.getElementById("cancel-engineer-btn").addEventListener("click", () => {
    resetEngineerForm();
});

// Create or update an engineer
document.getElementById("engineer-form").addEventListener("submit", async (ev) => {
    ev.preventDefault();

    const form = ev.target;
    const msg = document.getElementById("engineer-form-msg");

    const payload = {
        fullName: form.elements.namedItem("fullName").value.trim(),
        team: form.elements.namedItem("team").value.trim(),
        monthlyTokenLimit: Number(
            form.elements.namedItem("monthlyTokenLimit").value
        )
    };

    const isEditing = editingEngineerId !== null;

    msg.textContent = isEditing ? "Updating engineer…" : "Creating engineer…";
    msg.className = "msg";

    try {
        await fetchJSON(
            isEditing
                ? `${API.engineers}/${editingEngineerId}`
                : API.engineers,
            {
                method: isEditing ? "PUT" : "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload)
            }
        );

        toast(
            isEditing ? "Engineer updated successfully." : "Engineer created successfully.",
            "ok"
        );

        resetEngineerForm();

        await Promise.all([
            loadEngineersAndQuotas(),
            loadUsageFormOptions()
        ]);

    } catch (err) {
        msg.textContent = `✗ ${err.message}`;
        msg.className = "msg err";
    }
});

document.getElementById("engineers-grid").addEventListener("click", async (ev) => {
    const button = ev.target.closest("button[data-action]");

    if (!button) return;

    const id = Number(button.dataset.id);
    const action = button.dataset.action;

    // Edit engineer information
    if (action === "edit-engineer") {
        try {
            const engineers = await fetchJSON(API.engineers);
            const engineer = engineers.find(e => e.id === id);

            if (!engineer) {
                toast("Engineer not found.", "err");
                return;
            }

            const form = document.getElementById("engineer-form");

            editingEngineerId = id;

            form.elements.namedItem("fullName").value = engineer.fullName;
            form.elements.namedItem("team").value = engineer.team;
            form.elements.namedItem("monthlyTokenLimit").value =
                engineer.monthlyTokenLimit;

            form.hidden = false;

            document.getElementById("engineer-form-title").textContent =
                `Edit engineer #${id}`;

            document.getElementById("engineer-submit-btn").textContent =
                "Save changes";

            document.getElementById("engineer-form-msg").textContent = "";

            form.scrollIntoView({ behavior: "smooth" });

        } catch (err) {
            toast(`Could not load engineer: ${err.message}`, "err");
        }

        return;
    }

    // Activate or deactivate engineer
    if (action === "toggle-engineer") {
        const currentlyActive = button.dataset.active === "true";
        const newStatus = !currentlyActive;

        const actionText = newStatus ? "activate" : "deactivate";

        if (!confirm(`Are you sure you want to ${actionText} this engineer?`)) {
            return;
        }

        try {
            await fetchJSON(`${API.engineers}/${id}/status`, {
                method: "PATCH",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ active: newStatus })
            });

            toast(
                `Engineer ${newStatus ? "activated" : "deactivated"} successfully.`,
                "ok"
            );

            await Promise.all([
                loadEngineersAndQuotas(),
                loadUsageFormOptions()
            ]);

        } catch (err) {
            toast(`Status update failed: ${err.message}`, "err");
        }
    }
});

async function loadModels() {
    const tbody = document.querySelector("#models-table tbody");
    tbody.innerHTML = `<tr><td colspan="5" class="muted">Loading…</td></tr>`;
    try {
        const models = await fetchJSON(API.models);
        if (!models.length) {
            tbody.innerHTML = `<tr><td colspan="5" class="muted">No models found.</td></tr>`;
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
                <td class="actions-cell">
                    <button
                        class="btn ${m.active ? "danger" : "primary"} small"
                        data-action="toggle-model"
                        data-id="${m.id}"
                        data-active="${m.active}">
                        ${m.active ? "Deactivate" : "Activate"}
                    </button>
                </td>
            </tr>
        `).join("");
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="5" class="msg err">${escapeHtml(err.message)}</td></tr>`;
    }
}
document.querySelector("#models-table tbody").addEventListener("click", async (event) => {
    const button = event.target.closest('[data-action="toggle-model"]');

    if (!button) return;

    const modelId = button.dataset.id;
    const currentlyActive = button.dataset.active === "true";
    const newStatus = !currentlyActive;

    const action = newStatus ? "activate" : "deactivate";

    if (!confirm(`Are you sure you want to ${action} this model?`)) {
        return;
    }

    try {
        await fetchJSON(`${API.models}/${modelId}/status`, {
            method: "PATCH",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ active: newStatus })
        });

        toast(`Model ${action}d successfully.`);

        await loadModels();
        await loadUsageFormOptions();

    } catch (error) {
        toast(error.message);
    }
});

const addModelBtn = document.getElementById("add-model-btn");
const modelForm = document.getElementById("model-form");
const modelFormMsg = document.getElementById("model-form-msg");

addModelBtn.addEventListener("click", () => {
    modelForm.reset();
    modelFormMsg.textContent = "";
    modelForm.classList.remove("hidden");
});

document.getElementById("cancel-model-btn").addEventListener("click", () => {
    modelForm.reset();
    modelFormMsg.textContent = "";
    modelForm.classList.add("hidden");
});

modelForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const provider = document.getElementById("model-provider").value.trim();
    const modelName = document.getElementById("model-name").value.trim();

    try {
        await fetchJSON(API.models, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                provider,
                modelName
            })
        });

        toast("AI model added successfully.");

        modelForm.reset();
        modelForm.classList.add("hidden");
        modelFormMsg.textContent = "";

        await loadModels();
        await loadUsageFormOptions();

    } catch (error) {
        modelFormMsg.textContent = error.message;
    }
});

let editingUsageId = null;

function resetUsageForm() {
    const form = document.getElementById("usage-form");

    form.reset();
    editingUsageId = null;

    document.getElementById("usage-form-title").textContent =
        "Record a new usage event";

    document.getElementById("usage-submit-btn").textContent =
        "Record usage";

    document.getElementById("cancel-edit-btn").hidden = true;

    const msg = document.getElementById("usage-form-msg");
    msg.textContent = "";
    msg.className = "msg";
}

function toDateTimeLocal(value) {
    return value ? value.slice(0, 16) : "";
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
        const activeEngineers = engineers.filter(e => e.active);
        const activeModels = models.filter(m => m.active);

        engineerSelect.innerHTML = activeEngineers.length
            ? activeEngineers.map(e =>
                `<option value="${e.id}">${escapeHtml(e.fullName)} (${escapeHtml(e.team)})</option>`
            ).join("")
            : `<option value="">No active engineers available</option>`;

        quotaSelect.innerHTML = engineers.map(e =>
            `<option value="${e.id}">${escapeHtml(e.fullName)}${e.active ? "" : " (inactive)"}</option>`
        ).join("");

        modelSelect.innerHTML = activeModels.length
            ? activeModels.map(m =>
                `<option value="${m.id}">${escapeHtml(m.provider)} · ${escapeHtml(m.modelName)}</option>`
            ).join("")
            : `<option value="">No active models available</option>`;
    } catch (err) {
        toast(`Failed to load form options: ${err.message}`, "err");
    }
}

document.getElementById("usage-form").addEventListener("submit", async (ev) => {
    ev.preventDefault();

    const form = ev.target;
    const msg = document.getElementById("usage-form-msg");

    const dateTime = form.elements.namedItem("usedAt").value;

    const payload = {
        engineerId: Number(form.elements.namedItem("engineerId").value),
        modelId: Number(form.elements.namedItem("modelId").value),
        inputTokens: Number(form.elements.namedItem("inputTokens").value),
        outputTokens: Number(form.elements.namedItem("outputTokens").value),
        purpose: form.elements.namedItem("purpose").value.trim(),
        usedAt: dateTime ? `${dateTime}:00` : null
    };

    if (!payload.purpose) {
        msg.textContent = "Purpose is required.";
        msg.className = "msg err";
        return;
    }

    const isEditing = editingUsageId !== null;

    msg.textContent = isEditing ? "Updating…" : "Saving…";
    msg.className = "msg";

    try {
        const result = await fetchJSON(
            isEditing ? `${API.usages}/${editingUsageId}` : API.usages,
            {
                method: isEditing ? "PUT" : "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload)
            }
        );

        toast(
            isEditing
                ? `Usage #${editingUsageId} updated.`
                : `Usage recorded for ${result.engineerName}.`,
            "ok"
        );

        resetUsageForm();

        await Promise.all([
            loadUsages(),
            loadEngineersAndQuotas()
        ]);

    } catch (err) {
        msg.textContent = `✗ ${err.message}`;
        msg.className = "msg err";
    }
});

async function loadUsages() {
    const tbody = document.querySelector("#usages-table tbody");

    tbody.innerHTML =
        `<tr><td colspan="8" class="muted">Loading…</td></tr>`;

    try {
        const usages = await fetchJSON(API.usages);

        if (!usages.length) {
            tbody.innerHTML =
                `<tr><td colspan="8" class="muted">No usage records yet.</td></tr>`;
            return;
        }

        usages.sort(
            (a, b) => new Date(b.usedAt) - new Date(a.usedAt)
        );

        tbody.innerHTML = usages.map(u => `
            <tr>
                <td>${u.id}</td>
                <td>${escapeHtml(u.engineerName)}</td>
                <td>${escapeHtml(u.modelName)}</td>
                <td>${formatNum(u.inputTokens)}</td>
                <td>${formatNum(u.outputTokens)}</td>
                <td>${escapeHtml(u.purpose)}</td>
                <td>${formatDate(u.usedAt)}</td>
                <td>
                    <div class="actions-cell">
                        <button
                            class="btn secondary small"
                            data-action="edit"
                            data-id="${u.id}">
                            Edit
                        </button>

                        <button
                            class="btn danger small"
                            data-action="delete"
                            data-id="${u.id}">
                            Delete
                        </button>
                    </div>
                </td>
            </tr>
        `).join("");

    } catch (err) {
        tbody.innerHTML =
            `<tr><td colspan="8" class="msg err">${escapeHtml(err.message)}</td></tr>`;
    }
}

document.querySelector("#usages-table tbody").addEventListener("click", async (ev) => {
    const button = ev.target.closest("button[data-action]");

    if (!button) return;

    const id = Number(button.dataset.id);
    const action = button.dataset.action;

    if (action === "edit") {
        try {
            const usages = await fetchJSON(API.usages);
            const usage = usages.find(u => u.id === id);

            if (!usage) {
                toast("Usage record not found.", "err");
                return;
            }

            const form = document.getElementById("usage-form");

            editingUsageId = id;

            form.elements.namedItem("engineerId").value =
                usage.engineerId ?? "";

            form.elements.namedItem("modelId").value =
                usage.modelId ?? "";

            form.elements.namedItem("inputTokens").value =
                usage.inputTokens;

            form.elements.namedItem("outputTokens").value =
                usage.outputTokens;

            form.elements.namedItem("purpose").value =
                usage.purpose;

            form.elements.namedItem("usedAt").value =
                toDateTimeLocal(usage.usedAt);

            document.getElementById("usage-form-title").textContent =
                `Edit usage #${id}`;

            document.getElementById("usage-submit-btn").textContent =
                "Save changes";

            document.getElementById("cancel-edit-btn").hidden = false;

            document.getElementById("usage-form-msg").textContent = "";

            form.scrollIntoView({ behavior: "smooth" });

        } catch (err) {
            toast(`Could not load usage: ${err.message}`, "err");
        }

        return;
    }

    if (action === "delete") {
        const confirmed = confirm(
            `Are you sure you want to delete usage record #${id}? This action cannot be undone.`
        );

        if (!confirmed) return;

        try {
            await fetchJSON(`${API.usages}/${id}`, {
                method: "DELETE"
            });

            toast(`Usage #${id} deleted.`, "ok");

            if (editingUsageId === id) {
                resetUsageForm();
            }

            await Promise.all([
                loadUsages(),
                loadEngineersAndQuotas()
            ]);

        } catch (err) {
            toast(`Delete failed: ${err.message}`, "err");
        }
    }
});

document.getElementById("cancel-edit-btn").addEventListener("click", resetUsageForm);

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