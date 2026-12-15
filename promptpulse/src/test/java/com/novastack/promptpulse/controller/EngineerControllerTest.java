package com.novastack.promptpulse.controller;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.novastack.promptpulse.dto.EngineerRequest;
import com.novastack.promptpulse.dto.EngineerResponse;
import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.exception.GlobalExceptionHandler;
import com.novastack.promptpulse.exception.ResourceNotFoundException;
import com.novastack.promptpulse.service.EngineerService;

@WebMvcTest(EngineerController.class)
@Import(GlobalExceptionHandler.class)
class EngineerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EngineerService engineerService;

    @Test
    void getAllEngineers_shouldReturnEngineers() throws Exception {

        when(engineerService.getAllEngineers()).thenReturn(List.of(
                new EngineerResponse(
                        1L, "Nour Ben Salem", "Platform", 10000, true
                ),
                new EngineerResponse(
                        2L, "Yassine Trabelsi", "Data", 16000, true
                )
        ));

        mockMvc.perform(get("/api/engineers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].fullName").value("Nour Ben Salem"))
                .andExpect(jsonPath("$[0].team").value("Platform"))
                .andExpect(jsonPath("$[0].monthlyTokenLimit").value(10000))
                .andExpect(jsonPath("$[0].active").value(true));
    }

        @Test
        void createEngineer_shouldReturn201() throws Exception {

        when(engineerService.createEngineer(
                org.mockito.ArgumentMatchers.any(EngineerRequest.class)
        )).thenReturn(
                new EngineerResponse(
                        3L, "Ahmed Ben Ali", "Platform", 15000, true
                )
        );

        mockMvc.perform(post("/api/engineers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                                "fullName": "Ahmed Ben Ali",
                                "team": "Platform",
                                "monthlyTokenLimit": 15000
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.fullName").value("Ahmed Ben Ali"))
                .andExpect(jsonPath("$.active").value(true));
        }

        @Test
        void updateEngineer_shouldReturnUpdatedEngineer() throws Exception {

        when(engineerService.updateEngineer(
                org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any(EngineerRequest.class)
        )).thenReturn(
                new EngineerResponse(
                        1L, "Updated Name", "AI", 20000, true
                )
        );

        mockMvc.perform(put("/api/engineers/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                                "fullName": "Updated Name",
                                "team": "AI",
                                "monthlyTokenLimit": 20000
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Updated Name"))
                .andExpect(jsonPath("$.team").value("AI"))
                .andExpect(jsonPath("$.monthlyTokenLimit").value(20000));
        }

        @Test
        void updateEngineerStatus_shouldDeactivateEngineer() throws Exception {

        when(engineerService.updateEngineerStatus(1L, false))
                .thenReturn(
                        new EngineerResponse(
                                1L, "Ahmed", "Platform", 15000, false
                        )
                );

        mockMvc.perform(patch("/api/engineers/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                                "active": false
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
        }

        @Test
        void createEngineer_shouldReturn400_whenFullNameIsBlank() throws Exception {

        mockMvc.perform(post("/api/engineers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                                "fullName": "   ",
                                "team": "Platform",
                                "monthlyTokenLimit": 15000
                        }
                        """))
                .andExpect(status().isBadRequest());

        verify(engineerService, never())
                .createEngineer(org.mockito.ArgumentMatchers.any());
        }

    @Test
    void getQuota_shouldReturnEngineerQuota() throws Exception {

        when(engineerService.getQuota(1L)).thenReturn(
                new QuotaResponse(
                        1L,
                        "Nour Ben Salem",
                        10000L,
                        8500L,
                        1500L,
                        85.0,
                        "Near limit"
                )
        );

        mockMvc.perform(get("/api/engineers/1/quota"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.engineerId").value(1))
                .andExpect(jsonPath("$.engineerName").value("Nour Ben Salem"))
                .andExpect(jsonPath("$.monthlyTokenLimit").value(10000))
                .andExpect(jsonPath("$.consumedTokens").value(8500))
                .andExpect(jsonPath("$.remainingTokens").value(1500))
                .andExpect(jsonPath("$.usagePercentage").value(85.0))
                .andExpect(jsonPath("$.status").value("Near limit"));
    }

    @Test
    void getQuota_shouldReturn404_whenEngineerDoesNotExist() throws Exception {

        when(engineerService.getQuota(999L))
                .thenThrow(new ResourceNotFoundException("Engineer not found."));

        mockMvc.perform(get("/api/engineers/999/quota"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Engineer not found."));
    }
}
