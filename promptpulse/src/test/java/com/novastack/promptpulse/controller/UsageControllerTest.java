package com.novastack.promptpulse.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.novastack.promptpulse.dto.UsageResponse;
import com.novastack.promptpulse.exception.GlobalExceptionHandler;
import com.novastack.promptpulse.exception.ResourceNotFoundException;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.model.LlmModel;
import com.novastack.promptpulse.model.UsageLog;
import com.novastack.promptpulse.service.UsageService;

@WebMvcTest(UsageController.class)
@Import(GlobalExceptionHandler.class)
class UsageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsageService usageService;

    @Test
    void getAllUsages_shouldReturnUsages() throws Exception {

        LocalDateTime usedAt = LocalDateTime.of(2026, 12, 14, 10, 30);

        when(usageService.getAllUsages()).thenReturn(List.of(
                new UsageResponse(
                        1L,
                        1L,
                        "Nour Ben Salem",
                        1L,
                        "ChatGPT",
                        1000,
                        500,
                        "Code review",
                        usedAt
                )
        ));

        mockMvc.perform(get("/api/usages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].engineerName").value("Nour Ben Salem"))
                .andExpect(jsonPath("$[0].modelName").value("ChatGPT"))
                .andExpect(jsonPath("$[0].inputTokens").value(1000))
                .andExpect(jsonPath("$[0].outputTokens").value(500))
                .andExpect(jsonPath("$[0].purpose").value("Code review"))
                .andExpect(jsonPath("$[0].usedAt").value("2026-12-14T10:30:00"));
    }

    @Test
    void getAllUsages_shouldReturnEmptyList_whenNoUsagesExist() throws Exception {

        when(usageService.getAllUsages()).thenReturn(List.of());

        mockMvc.perform(get("/api/usages"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void recordUsage_shouldReturn201_whenRequestIsValid() throws Exception {

        LocalDateTime usedAt = LocalDateTime.of(2026, 12, 14, 11, 0);

        Engineer engineer = mock(Engineer.class);
        LlmModel model = mock(LlmModel.class);
        UsageLog savedUsage = mock(UsageLog.class);

        when(engineer.getFullName()).thenReturn("Nour Ben Salem");
        when(model.getModelName()).thenReturn("ChatGPT");

        when(savedUsage.getId()).thenReturn(10L);
        when(savedUsage.getEngineer()).thenReturn(engineer);
        when(savedUsage.getModel()).thenReturn(model);
        when(savedUsage.getInputTokens()).thenReturn(120);
        when(savedUsage.getOutputTokens()).thenReturn(80);
        when(savedUsage.getPurpose()).thenReturn("Code review");
        when(savedUsage.getUsedAt()).thenReturn(usedAt);

        when(usageService.recordUsage(
                1L, 1L, 120, 80, "Code review", null
        )).thenReturn(savedUsage);

        mockMvc.perform(post("/api/usages")
                        .contentType("application/json")
                        .content("""
                                {
                                    "engineerId": 1,
                                    "modelId": 1,
                                    "inputTokens": 120,
                                    "outputTokens": 80,
                                    "purpose": "Code review"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.engineerName").value("Nour Ben Salem"))
                .andExpect(jsonPath("$.modelName").value("ChatGPT"))
                .andExpect(jsonPath("$.inputTokens").value(120))
                .andExpect(jsonPath("$.outputTokens").value(80))
                .andExpect(jsonPath("$.purpose").value("Code review"))
                .andExpect(jsonPath("$.usedAt").value("2026-12-14T11:00:00"));
    }

        @Test
        void recordUsage_shouldPassProvidedDateTime() throws Exception {

        LocalDateTime usedAt = LocalDateTime.of(2026, 11, 20, 14, 30);

        Engineer engineer = mock(Engineer.class);
        LlmModel model = mock(LlmModel.class);
        UsageLog savedUsage = mock(UsageLog.class);

        when(engineer.getFullName()).thenReturn("Nour Ben Salem");
        when(model.getModelName()).thenReturn("ChatGPT");

        when(savedUsage.getId()).thenReturn(11L);
        when(savedUsage.getEngineer()).thenReturn(engineer);
        when(savedUsage.getModel()).thenReturn(model);
        when(savedUsage.getInputTokens()).thenReturn(120);
        when(savedUsage.getOutputTokens()).thenReturn(80);
        when(savedUsage.getPurpose()).thenReturn("Code review");
        when(savedUsage.getUsedAt()).thenReturn(usedAt);

        when(usageService.recordUsage(
                1L, 1L, 120, 80, "Code review", usedAt
        )).thenReturn(savedUsage);

        mockMvc.perform(post("/api/usages")
                        .contentType("application/json")
                        .content("""
                                {
                                        "engineerId": 1,
                                        "modelId": 1,
                                        "inputTokens": 120,
                                        "outputTokens": 80,
                                        "purpose": "Code review",
                                        "usedAt": "2026-11-20T14:30:00"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usedAt")
                        .value("2026-11-20T14:30:00"));
        }

        @Test
        void updateUsage_shouldReturnUpdatedRecord() throws Exception {

        LocalDateTime usedAt = LocalDateTime.of(2026, 11, 20, 14, 30);

        Engineer engineer = mock(Engineer.class);
        LlmModel model = mock(LlmModel.class);
        UsageLog updatedUsage = mock(UsageLog.class);

        when(engineer.getFullName()).thenReturn("Nour Ben Salem");
        when(model.getModelName()).thenReturn("ChatGPT");

        when(updatedUsage.getId()).thenReturn(10L);
        when(updatedUsage.getEngineer()).thenReturn(engineer);
        when(updatedUsage.getModel()).thenReturn(model);
        when(updatedUsage.getInputTokens()).thenReturn(250);
        when(updatedUsage.getOutputTokens()).thenReturn(150);
        when(updatedUsage.getPurpose()).thenReturn("Updated code review");
        when(updatedUsage.getUsedAt()).thenReturn(usedAt);

        when(usageService.updateUsage(
                10L, 1L, 1L, 250, 150,
                "Updated code review", usedAt
        )).thenReturn(updatedUsage);

        mockMvc.perform(put("/api/usages/10")
                        .contentType("application/json")
                        .content("""
                                {
                                        "engineerId": 1,
                                        "modelId": 1,
                                        "inputTokens": 250,
                                        "outputTokens": 150,
                                        "purpose": "Updated code review",
                                        "usedAt": "2026-11-20T14:30:00"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.inputTokens").value(250))
                .andExpect(jsonPath("$.outputTokens").value(150))
                .andExpect(jsonPath("$.purpose").value("Updated code review"))
                .andExpect(jsonPath("$.usedAt").value("2026-11-20T14:30:00"));
        }

        @Test
        void deleteUsage_shouldReturn204() throws Exception {

        mockMvc.perform(delete("/api/usages/10"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(usageService).deleteUsage(10L);
        }

        @Test
        void deleteUsage_shouldReturn404_whenUsageDoesNotExist()
                throws Exception {

        doThrow(new ResourceNotFoundException("Usage record not found."))
                .when(usageService).deleteUsage(999L);

        mockMvc.perform(delete("/api/usages/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value("Usage record not found."));
        }

    @Test
    void recordUsage_shouldReturn400_whenInputIsInvalid() throws Exception {

        when(usageService.recordUsage(
                1L, 1L, -10, 80, "Code review", null
        )).thenThrow(new IllegalArgumentException(
                "Token counts must be non-negative."
        ));

        mockMvc.perform(post("/api/usages")
                        .contentType("application/json")
                        .content("""
                                {
                                    "engineerId": 1,
                                    "modelId": 1,
                                    "inputTokens": -10,
                                    "outputTokens": 80,
                                    "purpose": "Code review"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Token counts must be non-negative."));
    }

    @Test
    void recordUsage_shouldReturn404_whenEngineerDoesNotExist() throws Exception {

        when(usageService.recordUsage(
                999L, 1L, 120, 80, "Code review", null
        )).thenThrow(new ResourceNotFoundException("Engineer not found."));

        mockMvc.perform(post("/api/usages")
                        .contentType("application/json")
                        .content("""
                                {
                                    "engineerId": 999,
                                    "modelId": 1,
                                    "inputTokens": 120,
                                    "outputTokens": 80,
                                    "purpose": "Code review"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Engineer not found."));
    }

    @Test
    void recordUsage_shouldReturn404_whenModelDoesNotExist() throws Exception {

        when(usageService.recordUsage(
                1L, 999L, 120, 80, "Code review", null
        )).thenThrow(new ResourceNotFoundException("Model not found."));

        mockMvc.perform(post("/api/usages")
                        .contentType("application/json")
                        .content("""
                                {
                                    "engineerId": 1,
                                    "modelId": 999,
                                    "inputTokens": 120,
                                    "outputTokens": 80,
                                    "purpose": "Code review"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Model not found."));
    }
}
