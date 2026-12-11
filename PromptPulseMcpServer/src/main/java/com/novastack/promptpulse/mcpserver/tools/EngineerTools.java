package com.novastack.promptpulse.mcpserver.tools;

import java.util.List;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.service.EngineerResolver;
import com.novastack.promptpulse.mcpserver.service.EngineerResolver.Resolution;

@Component
public class EngineerTools {

    private final EngineerResolver engineerResolver;

    public EngineerTools(EngineerResolver engineerResolver) {
        this.engineerResolver = engineerResolver;
    }

    @McpTool(
        name = "findEngineer",
        description = """
            Finds an engineer using their full name, partial name,
            or a potentially misspelled name.

            Returns the canonical database name when an exact match
            is found. For partial or fuzzy matches, asks for user
            confirmation before accessing usage information.
            If multiple candidates are found, the user must choose.
            """
    )
    public String findEngineer(
            @McpToolParam(
                description = "The full name, partial name, or approximate name of the engineer."
            )
            String name
    ) {

        Resolution resolution = engineerResolver.resolve(name);

        List<Engineer> candidates = resolution.candidates();

        return switch (resolution.status()) {

            case EXACT_MATCH -> {
                Engineer engineer = candidates.get(0);

                yield """
                    EXACT_MATCH
                    Engineer found: %s
                    Canonical name: %s
                    You can now use this canonical name with the monthly usage tools.
                    """.formatted(
                        engineer.getFullName(),
                        engineer.getFullName()
                    );
            }

            case PARTIAL_MATCH -> {
                Engineer engineer = candidates.get(0);

                yield """
                    PARTIAL_MATCH
                    Possible engineer: %s

                    Ask the user to confirm this identity before retrieving
                    their monthly usage information.
                    """.formatted(engineer.getFullName());
            }

            case POSSIBLE_MATCH -> {
                Engineer engineer = candidates.get(0);

                yield """
                    POSSIBLE_MATCH
                    Did you mean: %s?

                    This is a fuzzy match. Ask the user for confirmation
                    before retrieving monthly usage information.
                    """.formatted(engineer.getFullName());
            }

            case AMBIGUOUS -> {
                StringBuilder result = new StringBuilder();

                result.append("AMBIGUOUS\n");
                result.append("Several engineers match the provided name:\n");

                for (Engineer engineer : candidates) {
                    result.append("- ")
                          .append(engineer.getFullName())
                          .append("\n");
                }

                result.append(
                    "\nAsk the user to select one engineer. "
                    + "Do not retrieve usage information yet."
                );

                yield result.toString();
            }

            case NOT_FOUND -> """
                NOT_FOUND
                No engineer matches the provided name.

                Ask the user to check the spelling or provide another name.
                """;
        };
    }
}
