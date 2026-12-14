package com.novastack.promptpulse.controller;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.novastack.promptpulse.dto.ModelResponse;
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
}
