package com.novastack.promptpulse.controller;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.novastack.promptpulse.service.AiAssistantService;

@WebMvcTest(AiController.class)
class AiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AiAssistantService aiAssistantService;

    @Test
    void ask_shouldReturnAnswer_whenRequestIsValid() throws Exception {
        // Arrange
        when(aiAssistantService.ask(
                "How many tokens has Nour used?",
                "conversation-123"
        )).thenReturn("Nour has used 8500 tokens.");

        // Act & Assert
        mockMvc.perform(post("/api/ai/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "question": "How many tokens has Nour used?",
                                    "conversationId": "conversation-123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer")
                        .value("Nour has used 8500 tokens."));

        verify(aiAssistantService).ask(
                "How many tokens has Nour used?",
                "conversation-123"
        );
    }

    @Test
    void ask_shouldReturnBadRequest_whenJsonIsMalformed() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/ai/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "question": "Hello",
                                    "conversationId":
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(aiAssistantService);
    }
}
