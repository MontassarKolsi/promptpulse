package com.novastack.promptpulse.controller;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.novastack.promptpulse.dto.ModelRequest; 
import com.novastack.promptpulse.dto.ModelResponse;
import com.novastack.promptpulse.exception.ResourceNotFoundException;
import com.novastack.promptpulse.service.ModelService;

@WebMvcTest(ModelController.class)
class ModelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ModelService modelService;

    @Test
    void getAllModels_shouldReturnModels() throws Exception {

        when(modelService.getAllModels()).thenReturn(List.of(
                new ModelResponse(1L, "OpenAI", "ChatGPT", true),
                new ModelResponse(2L, "Anthropic", "Claude", true),
                new ModelResponse(3L, "DeepSeek", "DeepSeek", false)
        ));

        mockMvc.perform(get("/api/models"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].provider").value("OpenAI"))
                .andExpect(jsonPath("$[0].modelName").value("ChatGPT"))
                .andExpect(jsonPath("$[0].active").value(true))
                .andExpect(jsonPath("$[2].active").value(false));
    }

    @Test
    void getAllModels_shouldReturnEmptyList_whenNoModelsExist() throws Exception {

        when(modelService.getAllModels()).thenReturn(List.of());

        mockMvc.perform(get("/api/models"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void createModel_shouldReturnCreatedModel() throws Exception {

        when(modelService.createModel(any(ModelRequest.class)))
                .thenReturn(new ModelResponse(
                        4L,
                        "Google",
                        "Gemini",
                        true
                ));

        mockMvc.perform(post("/api/models")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "provider": "Google",
                                    "modelName": "Gemini"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.provider").value("Google"))
                .andExpect(jsonPath("$.modelName").value("Gemini"))
                .andExpect(jsonPath("$.active").value(true));

        verify(modelService).createModel(any(ModelRequest.class));
    }

    @Test
    void createModel_shouldReturnBadRequest_whenProviderIsBlank()
            throws Exception {

        mockMvc.perform(post("/api/models")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "provider": " ",
                                    "modelName": "Gemini"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(modelService, never()).createModel(any(ModelRequest.class));
    }

    @Test
    void updateModelStatus_shouldReturnUpdatedModel_whenDeactivating() throws Exception {
        ModelResponse response = new ModelResponse(
                1L, "Ollama", "qwen3.5:9b", false
        );

        when(modelService.updateModelStatus(1L, false))
                .thenReturn(response);

        mockMvc.perform(patch("/api/models/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "active": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.provider").value("Ollama"))
                .andExpect(jsonPath("$.active").value(false));

        verify(modelService).updateModelStatus(1L, false);
    }

    @Test
    void updateModelStatus_shouldReturnBadRequest_whenActiveIsNull() throws Exception {
        mockMvc.perform(patch("/api/models/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "active": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(modelService, never()).updateModelStatus(eq(1L), any(Boolean.class));
    }

    @Test
    void updateModelStatus_shouldReturnNotFound_whenModelDoesNotExist() throws Exception {
        when(modelService.updateModelStatus(99L, false))
                .thenThrow(new ResourceNotFoundException("Model not found."));

        mockMvc.perform(patch("/api/models/99/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "active": false
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Model not found."));

        verify(modelService).updateModelStatus(99L, false);
    }

}
