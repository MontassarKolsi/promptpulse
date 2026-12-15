package com.novastack.promptpulse.dto;

import java.time.LocalDateTime;

public record UsageRequest(
        Long engineerId,
        Long modelId,
        Integer inputTokens,
        Integer outputTokens,
        String purpose,
        LocalDateTime usedAt
) {
}