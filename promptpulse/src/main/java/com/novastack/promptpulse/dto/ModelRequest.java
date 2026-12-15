package com.novastack.promptpulse.dto;

import jakarta.validation.constraints.NotBlank;

public record ModelRequest(

        @NotBlank(message = "Provider is required.")
        String provider,

        @NotBlank(message = "Model name is required.")
        String modelName

) {}