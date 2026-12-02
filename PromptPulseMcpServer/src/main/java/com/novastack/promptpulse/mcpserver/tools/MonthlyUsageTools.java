package com.novastack.promptpulse.mcpserver.tools;

import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.repository.EngineerRepository;
import com.novastack.promptpulse.mcpserver.repository.UsageLogRepository;

import org.springframework.stereotype.Component;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;

import java.time.LocalDateTime;
import java.time.YearMonth;

@Component
public class MonthlyUsageTools {

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public MonthlyUsageTools(
            EngineerRepository engineerRepository,
            UsageLogRepository usageLogRepository) {

        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @McpTool(
        name = "getMonthlyUsage",
        description = "Get an engineer's current month token consumption, quota, remaining tokens and status."
    )
    public String getMonthlyUsage(
            @McpToolParam(
                description = "The engineer's full name",
                required = true
            )
            String fullName) {

        Engineer engineer = engineerRepository
                .findByFullNameIgnoreCase(fullName)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Engineer not found: " + fullName
                    )
                );

        YearMonth currentMonth = YearMonth.now();

        LocalDateTime start = currentMonth
                .atDay(1)
                .atStartOfDay();

        LocalDateTime end = currentMonth
                .plusMonths(1)
                .atDay(1)
                .atStartOfDay();

        long consumed = usageLogRepository.sumTokensForEngineer(
                engineer.getId(), start, end
        );

        long quota = engineer.getMonthlyTokenLimit() != null ? engineer.getMonthlyTokenLimit() : 0L;
        long remaining = Math.max(quota - consumed, 0);

        String status;

        if (consumed >= quota) {
            status = "QUOTA REACHED";
        } else if (consumed >= quota * 0.8) {
            status = "NEAR LIMIT";
        } else {
            status = "NORMAL";
        }

        return """
                Engineer: %s
                Month: %s
                Consumed tokens: %d
                Monthly quota: %d
                Remaining tokens: %d
                Status: %s
                """.formatted(
                    engineer.getFullName(),
                    currentMonth,
                    consumed,
                    quota,
                    remaining,
                    status
                );
    }
}
