package com.novastack.promptpulse.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.novastack.promptpulse.dto.EngineerRequest;
import com.novastack.promptpulse.dto.EngineerResponse;
import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.exception.ResourceNotFoundException;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.model.LlmModel;
import com.novastack.promptpulse.repository.EngineerRepository;

@ExtendWith(MockitoExtension.class)
class EngineerServiceTest {

    @Mock
    private EngineerRepository engineerRepository;

    @Mock
    private UsageService usageService;

    @InjectMocks
    private EngineerService engineerService;

    private Engineer engineer;

    @BeforeEach
    void setUp() {
        engineer = mock(Engineer.class);
    }

    // ==============================
    // GET ALL ENGINEERS
    // ==============================

    @Test
    void getAllEngineers_shouldReturnEngineerResponses() {

        when(engineer.getId()).thenReturn(1L);
        when(engineer.getFullName()).thenReturn("Nour Ben Salem");
        when(engineer.getTeam()).thenReturn("Platform");
        when(engineer.getMonthlyTokenLimit()).thenReturn(10000);
        when(engineer.isActive()).thenReturn(true);

        when(engineerRepository.findAll())
                .thenReturn(List.of(engineer));

        List<EngineerResponse> result =
                engineerService.getAllEngineers();

        assertEquals(1, result.size());

        EngineerResponse response = result.get(0);

        assertEquals(1L, response.id());
        assertEquals("Nour Ben Salem", response.fullName());
        assertEquals("Platform", response.team());
        assertEquals(10000, response.monthlyTokenLimit());
        assertTrue(response.active());

        verify(engineerRepository).findAll();
    }

    @Test
    void getAllEngineers_shouldReturnEmptyList_whenNoEngineersExist() {

        when(engineerRepository.findAll()).thenReturn(List.of());

        List<EngineerResponse> result =
                engineerService.getAllEngineers();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
    
    @Test
    void createEngineer_shouldCreateActiveEngineer() {

        EngineerRequest request = new EngineerRequest(
                "Ahmed Ben Ali",
                "Platform",
                15000
        );

        when(engineerRepository.save(any(Engineer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EngineerResponse result = engineerService.createEngineer(request);

        assertEquals("Ahmed Ben Ali", result.fullName());
        assertEquals("Platform", result.team());
        assertEquals(15000, result.monthlyTokenLimit());
        assertTrue(result.active());

        verify(engineerRepository).save(any(Engineer.class));
    }

    @Test
    void updateEngineer_shouldUpdateInformationAndPreserveRelationships() {

        Engineer existing = new Engineer(
                "Old Name", "Old Team", 10000, true
        );

        LlmModel model = new LlmModel("OpenAI", "GPT", true);
        existing.getModels().add(model);

        EngineerRequest request = new EngineerRequest(
                "New Name", "AI Team", 20000
        );

        when(engineerRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(engineerRepository.save(any(Engineer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EngineerResponse result =
                engineerService.updateEngineer(1L, request);

        assertEquals("New Name", result.fullName());
        assertEquals("AI Team", result.team());
        assertEquals(20000, result.monthlyTokenLimit());

        assertEquals(1, existing.getModels().size());
        assertTrue(existing.getModels().contains(model));

        verify(engineerRepository).save(existing);
    }

    @Test
    void updateEngineer_shouldThrowException_whenEngineerDoesNotExist() {

        when(engineerRepository.findById(999L))
                .thenReturn(Optional.empty());

        EngineerRequest request = new EngineerRequest(
                "Ahmed", "Platform", 10000
        );

        assertThrows(ResourceNotFoundException.class, () ->
                engineerService.updateEngineer(999L, request)
        );

        verify(engineerRepository, never()).save(any());
    }

    @Test
    void updateEngineerStatus_shouldDeactivateEngineer() {

        Engineer existing = new Engineer(
                "Ahmed", "Platform", 10000, true
        );

        when(engineerRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(engineerRepository.save(any(Engineer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EngineerResponse result =
                engineerService.updateEngineerStatus(1L, false);

        assertEquals(false, result.active());

        verify(engineerRepository).save(existing);
    }

    @Test
    void updateEngineerStatus_shouldReactivateEngineer() {

        Engineer existing = new Engineer(
                "Ahmed", "Platform", 10000, false
        );

        when(engineerRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(engineerRepository.save(any(Engineer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EngineerResponse result =
                engineerService.updateEngineerStatus(1L, true);

        assertTrue(result.active());
    }


    // ==============================
    // QUOTA CALCULATION
    // ==============================

    @Test
    void getQuota_shouldReturnNormalStatus_below80Percent() {

        QuotaResponse result = calculateQuota(7000L);

        assertEquals(7000L, result.consumedTokens());
        assertEquals(3000L, result.remainingTokens());
        assertEquals(70.0, result.usagePercentage(), 0.001);
        assertEquals("Normal", result.status());
    }

    @Test
    void getQuota_shouldReturnNearLimitStatus_at80Percent() {

        QuotaResponse result = calculateQuota(8000L);

        assertEquals(2000L, result.remainingTokens());
        assertEquals(80.0, result.usagePercentage(), 0.001);
        assertEquals("Near limit", result.status());
    }

    @Test
    void getQuota_shouldReturnNearLimitStatus_between80And100Percent() {

        QuotaResponse result = calculateQuota(8500L);

        assertEquals(1500L, result.remainingTokens());
        assertEquals(85.0, result.usagePercentage(), 0.001);
        assertEquals("Near limit", result.status());
    }

    @Test
    void getQuota_shouldReturnQuotaReached_at100Percent() {

        QuotaResponse result = calculateQuota(10000L);

        assertEquals(0L, result.remainingTokens());
        assertEquals(100.0, result.usagePercentage(), 0.001);
        assertEquals("Quota reached", result.status());
    }

    @Test
    void getQuota_shouldReturnQuotaReached_whenUsageExceedsLimit() {

        QuotaResponse result = calculateQuota(12000L);

        assertEquals(0L, result.remainingTokens());
        assertEquals(120.0, result.usagePercentage(), 0.001);
        assertEquals("Quota reached", result.status());
    }

    // ==============================
    // UNKNOWN ENGINEER
    // ==============================

    @Test
    void getQuota_shouldThrowException_whenEngineerDoesNotExist() {

        when(engineerRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> engineerService.getQuota(999L)
        );

        assertEquals("Engineer not found.", exception.getMessage());

        verifyNoInteractions(usageService);
    }

    // ==============================
    // HELPER
    // ==============================

    private QuotaResponse calculateQuota(Long consumedTokens) {

        when(engineer.getId()).thenReturn(1L);
        when(engineer.getFullName()).thenReturn("Nour Ben Salem");
        when(engineer.getMonthlyTokenLimit()).thenReturn(10000);

        when(engineerRepository.findById(1L))
                .thenReturn(Optional.of(engineer));

        when(usageService.getMonthlyTokens(1L))
                .thenReturn(consumedTokens);

        return engineerService.getQuota(1L);
    }
}
