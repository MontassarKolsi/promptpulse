package com.novastack.promptpulse.controller;

import static org.hamcrest.Matchers.containsString;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.novastack.promptpulse.service.AiAssistantService;

import reactor.core.publisher.Flux;

@WebMvcTest(AiController.class)
class AiStreamingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AiAssistantService aiAssistantService;

    @Test
    void stream_shouldReturnServerSentEvents_whenRequestIsValid() throws Exception {
        when(aiAssistantService.stream("Hello", "conversation-123"))
                .thenReturn(Flux.just("Hello", "How can I help?"));

        MvcResult result = mockMvc.perform(get("/api/ai/stream")
                        .param("question", "Hello")
                        .param("conversationId", "conversation-123"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.TEXT_EVENT_STREAM))
                .andExpect(content().string(containsString("Hello")))
                .andExpect(content().string(containsString("How can I help?")));

        verify(aiAssistantService).stream("Hello", "conversation-123");
    }

    @Test
    void stream_shouldReturnBadRequest_whenConversationIdIsMissing()
            throws Exception {

        mockMvc.perform(get("/api/ai/stream")
                        .param("question", "Hello"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(aiAssistantService);
    }
}