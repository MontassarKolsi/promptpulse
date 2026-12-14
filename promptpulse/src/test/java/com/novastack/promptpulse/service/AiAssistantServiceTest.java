package com.novastack.promptpulse.service;

import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.CallResponseSpec;
import org.springframework.ai.chat.client.ChatClient.ChatClientRequestSpec;
import org.springframework.ai.chat.client.ChatClient.StreamResponseSpec;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.tool.ToolCallbackProvider;

import reactor.core.publisher.Flux;

@ExtendWith(MockitoExtension.class)
class AiAssistantServiceTest {

    @Mock
    private ChatClient.Builder builder;

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClientRequestSpec requestSpec;

    @Mock
    private CallResponseSpec callResponseSpec;

    @Mock
    private StreamResponseSpec streamResponseSpec;

    @Mock
    private SessionService sessionService;

    @Mock
    private ToolCallbackProvider toolCallbackProvider;

    private AiAssistantService aiAssistantService;

    @BeforeEach
    void setUp() {
        when(builder.defaultSystem(any(String.class))).thenReturn(builder);
        when(builder.defaultAdvisors(anyList())).thenReturn(builder);
        when(builder.defaultTools(toolCallbackProvider)).thenReturn(builder);
        when(builder.build()).thenReturn(chatClient);

        aiAssistantService = new AiAssistantService(
                builder,
                sessionService,
                toolCallbackProvider
        );

        when(chatClient.prompt()).thenReturn(requestSpec);
    }

    @Test
    void ask_shouldReturnGeneratedAnswer() {
        when(requestSpec.user("Hello")).thenReturn(requestSpec);
        when(requestSpec.advisors(any(Consumer.class))).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(callResponseSpec);
        when(callResponseSpec.content()).thenReturn("Hello! How can I help?");

        String answer = aiAssistantService.ask("Hello", "conversation-123");

        assertEquals("Hello! How can I help?", answer);

        verify(requestSpec).user("Hello");
        verify(requestSpec).advisors(any(Consumer.class));
        verify(requestSpec).call();
    }

    @Test
    void stream_shouldReturnGeneratedResponseFlux() {
        Flux<String> expectedResponse = Flux.just("Hello", " there!");

        when(requestSpec.user("Hello")).thenReturn(requestSpec);
        when(requestSpec.advisors(any(Consumer.class))).thenReturn(requestSpec);
        when(requestSpec.stream()).thenReturn(streamResponseSpec);
        when(streamResponseSpec.content()).thenReturn(expectedResponse);

        Flux<String> response = aiAssistantService.stream(
                "Hello",
                "conversation-456"
        );

        assertEquals(
                expectedResponse.collectList().block(),
                response.collectList().block()
        );

        verify(requestSpec).user("Hello");
        verify(requestSpec).advisors(any(Consumer.class));
        verify(requestSpec).stream();
    }
}