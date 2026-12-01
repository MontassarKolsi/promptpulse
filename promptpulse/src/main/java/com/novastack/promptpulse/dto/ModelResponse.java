package com.novastack.promptpulse.dto;

import com.novastack.promptpulse.model.LlmModel;

public record ModelResponse(
        Long id,
        String provider,
        String modelName,
        boolean active
) {
    public static ModelResponse from(LlmModel model) {
        return new ModelResponse(
                model.getId(),
                model.getProvider(),
                model.getModelName(),
                model.isActive()
        );
    }
}
