
package com.novastack.promptpulse.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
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

                        When asked about actual engineer usage,
                        use the available MCP tools to retrieve
                        real figures from the database.

                        Never invent database usage figures.
                        If the required tool cannot provide the data,
                        explain that you cannot retrieve it.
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
