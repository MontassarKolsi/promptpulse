package com.novastack.promptpulse.controller;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
