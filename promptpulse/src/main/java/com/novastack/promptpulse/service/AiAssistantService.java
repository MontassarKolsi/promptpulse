package com.novastack.promptpulse.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AiAssistantService {

    private final ChatClient chatClient;

    public AiAssistantService(ChatClient.Builder builder) {

        this.chatClient = builder
                .defaultSystem("""
                        You are PromptPulse, an AI assistant for NovaStack.

                        You help engineers understand AI models,
                        token consumption and usage monitoring.

                        Never invent database usage figures.
                        If asked for actual usage statistics,
                        explain that database access is not yet available.
                        """)
                .build();
    }

    public String ask(String question) {

        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}