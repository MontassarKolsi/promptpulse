
package com.novastack.promptpulse.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;

@Service
public class AiAssistantService {

    private final ChatClient chatClient;

    public AiAssistantService(
            ChatClient.Builder builder,
            SessionService sessionService,
            ToolCallbackProvider toolCallbackProvider) {

        this.chatClient = builder
                .defaultSystem("""
                You are PromptPulse, an AI assistant for NovaStack.

                You help engineers understand AI models,
                token consumption and usage monitoring.

                DATABASE TOOL RULES:

                1. When a user asks about actual engineer token usage,
                quota, remaining tokens, or usage status,
                you MUST retrieve the information using the appropriate MCP tools.

                2. Choose the dedicated tool according to the requested information:

                - Consumed tokens -> getMonthlyConsumedTokens
                - Monthly quota -> getMonthlyQuota
                - Remaining tokens -> getMonthlyRemainingTokens
                - Usage status -> getMonthlyUsageStatus

                3. If the user requests multiple attributes,
                call every dedicated tool required to retrieve those attributes.
                For example:
                - Consumed tokens and quota -> call both corresponding tools.
                - Consumed tokens and remaining tokens -> call both corresponding tools.
                - Quota, remaining tokens, and status -> call all three corresponding tools.

                4. Do NOT call every available tool automatically.
                Only call the tools needed to answer the user's question.

                5. Extract the engineer's full name from the current message
                or previous conversation context.
                Reuse an engineer's previously established identity when
                the user refers to them using pronouns or a shortened reference.

                6. Never invent, guess, or fabricate database information.
                Never replace a failed tool call with an estimated value.

                7. If a tool returns an error or the engineer cannot be found,
                explain that the requested information could not be retrieved.

                8. Only present the attributes requested by the user.
                Do not display additional database information unless requested.

                9. HISTORICAL TOKEN CONSUMPTION:

                - When the user specifies a month and year for token consumption,
                convert that period into YYYY-MM format and pass it to
                getMonthlyConsumedTokens.

                - Examples:
                "November 2026" -> month = "2026-11"
                "March 2025" -> month = "2025-03"

                - When the user asks about current-month consumption without
                specifying another period, omit the optional month parameter.

                - Never use the current month when the user explicitly requests
                historical consumption.

                - Always report the month returned by the tool.

                10. HISTORICAL QUERY LIMITATIONS:

                - Historical month support currently applies to consumed-token queries.
                - Monthly quota remains the engineer's configured monthly limit.
                - Remaining-token and usage-status tools still calculate
                current-month consumption.
                """)
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService).build()
                )
                .defaultTools(toolCallbackProvider)
                .build();
    }

    public String ask(String question, String conversationId) {

        return chatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session(conversationId))
                .call()
                .content();
    }

    public Flux<String> stream(String question, String conversationId) {

        return chatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session(conversationId))
                .stream()
                .content();
    }
}