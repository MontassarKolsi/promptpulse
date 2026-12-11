package com.novastack.promptpulse.mcpserver.tools;

import java.time.LocalDateTime;
import java.time.YearMonth;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.repository.UsageLogRepository;
import com.novastack.promptpulse.mcpserver.service.EngineerResolver;
import com.novastack.promptpulse.mcpserver.service.EngineerResolver.Resolution;
import com.novastack.promptpulse.mcpserver.service.EngineerResolver.Status;

@Component
public class MonthlyUsageTools {

    private final EngineerResolver engineerResolver;
    private final UsageLogRepository usageLogRepository;

    public MonthlyUsageTools(
            EngineerResolver engineerResolver,
            UsageLogRepository usageLogRepository
    ) {
        this.engineerResolver = engineerResolver;
        this.usageLogRepository = usageLogRepository;
    }

    // =====================================================
    // TOOL 1: Get consumed tokens
    // =====================================================

    @McpTool(
        name = "getMonthlyConsumedTokens",
        description = """
            Retrieves the total number of tokens consumed by an engineer
            during the current month.

            Returns only the consumed token count, along with the engineer's
            name and the month.

            Use this tool when the user asks how many tokens an engineer
            has consumed or used this month.

            The engineer's full name is required.
            """
    )
    public String getMonthlyConsumedTokens(
            @McpToolParam(
                description = "The engineer's full name, extracted from the conversation.",
                required = true
            )
            String fullName) {

        Engineer engineer = findEngineer(fullName);
        long consumed = calculateConsumedTokens(engineer);

        return """
                Engineer: %s
                Month: %s
                Consumed tokens: %d
                """.formatted(
                    engineer.getFullName(),
                    YearMonth.now(),
                    consumed
                );
    }

    // =====================================================
    // TOOL 2: Get monthly quota
    // =====================================================

    @McpTool(
        name = "getMonthlyQuota",
        description = """
            Retrieves an engineer's monthly token quota.

            Returns the maximum number of tokens the engineer is allowed
            to consume per month, along with the engineer's name.

            Use this tool when the user asks about an engineer's monthly
            token limit, quota, or maximum allowed token consumption.

            The engineer's full name is required.
            """
    )
    public String getMonthlyQuota(
            @McpToolParam(
                description = "The engineer's full name, extracted from the conversation.",
                required = true
            )
            String fullName) {

        Engineer engineer = findEngineer(fullName);
        long quota = getQuota(engineer);

        return """
                Engineer: %s
                Monthly quota: %d
                """.formatted(
                    engineer.getFullName(),
                    quota
                );
    }

    // =====================================================
    // TOOL 3: Get remaining tokens
    // =====================================================

    @McpTool(
        name = "getMonthlyRemainingTokens",
        description = """
            Retrieves the number of tokens an engineer has remaining
            before reaching their monthly quota.

            This tool calculates the remaining tokens using the engineer's
            monthly quota and actual token consumption from the current month.

            Returns the remaining token count, along with the engineer's name.

            Use this tool when the user asks about remaining tokens,
            available tokens, or how many more tokens an engineer can consume.

            The engineer's full name is required.
            """
    )
    public String getMonthlyRemainingTokens(
            @McpToolParam(
                description = "The engineer's full name, extracted from the conversation.",
                required = true
            )
            String fullName) {

        Engineer engineer = findEngineer(fullName);

        long quota = getQuota(engineer);
        long consumed = calculateConsumedTokens(engineer);
        long remaining = Math.max(quota - consumed, 0);

        return """
                Engineer: %s
                Remaining tokens: %d
                """.formatted(
                    engineer.getFullName(),
                    remaining
                );
    }

    // =====================================================
    // TOOL 4: Get usage status
    // =====================================================

    @McpTool(
        name = "getMonthlyUsageStatus",
        description = """
            Retrieves an engineer's current monthly token usage status.

            The status can be:
            - NORMAL: consumption is below 80% of the monthly quota.
            - NEAR LIMIT: consumption has reached at least 80% of the quota.
            - QUOTA REACHED: consumption has reached or exceeded the quota.

            Use this tool when the user asks whether an engineer is
            approaching, reaching, or exceeding their monthly token limit.

            Returns the status and the engineer's name.

            The engineer's full name is required.
            """
    )
    public String getMonthlyUsageStatus(
            @McpToolParam(
                description = "The engineer's full name, extracted from the conversation.",
                required = true
            )
            String fullName) {

        Engineer engineer = findEngineer(fullName);

        long quota = getQuota(engineer);
        long consumed = calculateConsumedTokens(engineer);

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
                Usage status: %s
                """.formatted(
                    engineer.getFullName(),
                    status
                );
    }

    // =====================================================
    // SHARED PRIVATE METHODS (not exposed as MCP tools)
    // =====================================================

    private Engineer findEngineer(String fullName) {
        Resolution resolution = engineerResolver.resolve(fullName);

        if (resolution.status() == Status.EXACT_MATCH) {
            return resolution.candidates().get(0);
        }

        throw new IllegalArgumentException(
                switch (resolution.status()) {

                    case PARTIAL_MATCH ->
                            "Only a partial engineer name was matched. "
                            + "Ask the user to confirm the suggested engineer first: "
                            + resolution.candidates().get(0).getFullName();

                    case POSSIBLE_MATCH ->
                            "A possible engineer name match was found. "
                            + "Ask the user to confirm: "
                            + resolution.candidates().get(0).getFullName();

                    case AMBIGUOUS ->
                            "Multiple engineers match this name: "
                            + resolution.candidates().stream()
                                    .map(Engineer::getFullName)
                                    .toList()
                            + ". Ask the user to select one.";

                    case NOT_FOUND ->
                            "Engineer not found: " + fullName;

                    case EXACT_MATCH ->
                            "Unexpected engineer resolution state.";
                }
        );
    }

    private long calculateConsumedTokens(Engineer engineer) {

        YearMonth currentMonth = YearMonth.now();

        LocalDateTime start = currentMonth
                .atDay(1)
                .atStartOfDay();

        LocalDateTime end = currentMonth
                .plusMonths(1)
                .atDay(1)
                .atStartOfDay();

        Long consumed = usageLogRepository.sumTokensForEngineer(
                engineer.getId(),
                start,
                end
        );

        return consumed != null ? consumed : 0L;
    }

    private long getQuota(Engineer engineer) {

        return engineer.getMonthlyTokenLimit() != null
                ? engineer.getMonthlyTokenLimit()
                : 0L;
    }
}
