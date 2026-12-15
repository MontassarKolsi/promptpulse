package com.novastack.promptpulse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EngineerRequest(

        @NotBlank(message = "Full name is required.")
        String fullName,

        @NotBlank(message = "Team is required.")
        String team,

        @NotNull(message = "Monthly token limit is required.")
        @Positive(message = "Monthly token limit must be greater than zero.")
        Integer monthlyTokenLimit

) {
}