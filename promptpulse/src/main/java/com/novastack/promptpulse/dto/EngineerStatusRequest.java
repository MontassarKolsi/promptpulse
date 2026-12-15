package com.novastack.promptpulse.dto;

import jakarta.validation.constraints.NotNull;

public record EngineerStatusRequest(

        @NotNull(message = "Active status is required.")
        Boolean active

) {
}