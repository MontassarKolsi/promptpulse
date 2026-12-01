package com.novastack.promptpulse.dto;

import com.novastack.promptpulse.model.UsageLog;

import java.time.LocalDateTime;

public record UsageResponse(
        Long id,
        String engineerName,
        String modelName,
        Integer inputTokens,
        Integer outputTokens,
        String purpose,
        LocalDateTime usedAt
) {
    public static UsageResponse from(UsageLog usage) {
        return new UsageResponse(
                usage.getId(),
                usage.getEngineer().getFullName(),
                usage.getModel().getModelName(),
                usage.getInputTokens(),
                usage.getOutputTokens(),
                usage.getPurpose(),
                usage.getUsedAt()
        );
    }
}
