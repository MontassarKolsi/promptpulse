package com.novastack.promptpulse.dto;

import com.novastack.promptpulse.model.Engineer;

public record EngineerResponse(
        Long id,
        String fullName,
        String team,
        Integer monthlyTokenLimit,
        boolean active
) {
    public static EngineerResponse from(Engineer engineer) {
        return new EngineerResponse(
                engineer.getId(),
                engineer.getFullName(),
                engineer.getTeam(),
                engineer.getMonthlyTokenLimit(),
                engineer.isActive()
        );
    }
}
