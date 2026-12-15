
package com.novastack.promptpulse.dto;

import java.time.LocalDateTime;

import com.novastack.promptpulse.model.UsageLog;

public record UsageResponse(
        Long id,
        Long engineerId,
        String engineerName,
        Long modelId,
        String modelName,
        Integer inputTokens,
        Integer outputTokens,
        String purpose,
        LocalDateTime usedAt
) {
    public static UsageResponse from(UsageLog usage) {
        return new UsageResponse(
                usage.getId(),
                usage.getEngineer().getId(),
                usage.getEngineer().getFullName(),
                usage.getModel().getId(),
                usage.getModel().getModelName(),
                usage.getInputTokens(),
                usage.getOutputTokens(),
                usage.getPurpose(),
                usage.getUsedAt()
        );
    }
}
