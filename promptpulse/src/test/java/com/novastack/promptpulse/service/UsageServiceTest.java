package com.novastack.promptpulse.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.novastack.promptpulse.exception.ResourceNotFoundException;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.model.LlmModel;
import com.novastack.promptpulse.model.UsageLog;
import com.novastack.promptpulse.repository.EngineerRepository;
import com.novastack.promptpulse.repository.LlmModelRepository;
import com.novastack.promptpulse.repository.UsageLogRepository;

@ExtendWith(MockitoExtension.class)
class UsageServiceTest {

    @Mock
    private UsageLogRepository usageLogRepository;

    @Mock
    private EngineerRepository engineerRepository;

    @Mock
    private LlmModelRepository modelRepository;

    @InjectMocks
    private UsageService usageService;

    private Engineer engineer;
    private LlmModel model;

    @BeforeEach
    void setUp() {
        engineer = new Engineer(
                "Nour Ben Salem",
                "Platform",
                10000,
                true
        );

        model = new LlmModel(
                "OpenAI",
                "ChatGPT",
                true
        );
    }

    // ==============================
    // SUCCESSFUL USAGE RECORDING
    // ==============================

    @Test
    void recordUsage_shouldSaveUsage_whenDataIsValid() {

        when(engineerRepository.findById(1L))
                .thenReturn(Optional.of(engineer));

        when(modelRepository.findById(1L))
                .thenReturn(Optional.of(model));

        when(usageLogRepository.save(any(UsageLog.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UsageLog result = usageService.recordUsage(
                1L, 1L, 120, 80, "Code review"
        );

        assertNotNull(result);
        assertSame(engineer, result.getEngineer());
        assertSame(model, result.getModel());
        assertEquals(120, result.getInputTokens());
        assertEquals(80, result.getOutputTokens());
        assertEquals("Code review", result.getPurpose());
        assertNotNull(result.getUsedAt());

        verify(usageLogRepository).save(any(UsageLog.class));
    }

        @Test
        void recordUsage_shouldUseProvidedDateTime() {

        LocalDateTime customDate = LocalDateTime.of(
                2026, 11, 20, 14, 30
        );

        when(engineerRepository.findById(1L))
                .thenReturn(Optional.of(engineer));

        when(modelRepository.findById(1L))
                .thenReturn(Optional.of(model));

        when(usageLogRepository.save(any(UsageLog.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UsageLog result = usageService.recordUsage(
                1L, 1L, 120, 80, "Code review", customDate
        );

        assertEquals(customDate, result.getUsedAt());

        verify(usageLogRepository).save(any(UsageLog.class));
        }

    // ==============================
    // INPUT VALIDATION
    // ==============================

    @Test
    void recordUsage_shouldRejectNullEngineerId() {

        assertThrows(IllegalArgumentException.class, () ->
                usageService.recordUsage(
                        null, 1L, 100, 50, "Testing"
                )
        );

        verifyNoInteractions(engineerRepository, modelRepository,
                usageLogRepository);
    }

    @Test
    void recordUsage_shouldRejectNullModelId() {

        assertThrows(IllegalArgumentException.class, () ->
                usageService.recordUsage(
                        1L, null, 100, 50, "Testing"
                )
        );

        verifyNoInteractions(engineerRepository, modelRepository,
                usageLogRepository);
    }

    @Test
    void recordUsage_shouldRejectNullTokenCounts() {

        assertThrows(IllegalArgumentException.class, () ->
                usageService.recordUsage(
                        1L, 1L, null, 50, "Testing"
                )
        );

        verifyNoInteractions(engineerRepository, modelRepository,
                usageLogRepository);
    }

    @Test
    void recordUsage_shouldRejectNegativeInputTokens() {

        assertThrows(IllegalArgumentException.class, () ->
                usageService.recordUsage(
                        1L, 1L, -10, 50, "Testing"
                )
        );

        verifyNoInteractions(engineerRepository, modelRepository,
                usageLogRepository);
    }

    @Test
    void recordUsage_shouldRejectNegativeOutputTokens() {

        assertThrows(IllegalArgumentException.class, () ->
                usageService.recordUsage(
                        1L, 1L, 100, -10, "Testing"
                )
        );

        verifyNoInteractions(engineerRepository, modelRepository,
                usageLogRepository);
    }

    @Test
    void recordUsage_shouldRejectNullPurpose() {

        assertThrows(IllegalArgumentException.class, () ->
                usageService.recordUsage(
                        1L, 1L, 100, 50, null
                )
        );

        verifyNoInteractions(engineerRepository, modelRepository,
                usageLogRepository);
    }

    @Test
    void recordUsage_shouldRejectBlankPurpose() {

        assertThrows(IllegalArgumentException.class, () ->
                usageService.recordUsage(
                        1L, 1L, 100, 50, "   "
                )
        );

        verifyNoInteractions(engineerRepository, modelRepository,
                usageLogRepository);
    }

    
    // ==============================
    // UPDATED USAGE RECORDING
    // ==============================

        @Test
        void updateUsage_shouldUpdateExistingRecord() {

        LocalDateTime updatedDate = LocalDateTime.of(
                2026, 11, 20, 14, 30
        );

        UsageLog existingUsage = new UsageLog(
                engineer, model, 100, 50, "Old purpose"
        );

        when(usageLogRepository.findById(10L))
                .thenReturn(Optional.of(existingUsage));

        when(engineerRepository.findById(1L))
                .thenReturn(Optional.of(engineer));

        when(modelRepository.findById(1L))
                .thenReturn(Optional.of(model));

        when(usageLogRepository.save(any(UsageLog.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UsageLog result = usageService.updateUsage(
                10L, 1L, 1L, 250, 150,
                "Updated code review", updatedDate
        );

        assertSame(engineer, result.getEngineer());
        assertSame(model, result.getModel());
        assertEquals(250, result.getInputTokens());
        assertEquals(150, result.getOutputTokens());
        assertEquals("Updated code review", result.getPurpose());
        assertEquals(updatedDate, result.getUsedAt());

        verify(usageLogRepository).save(existingUsage);
        }

    // ==============================
    // RESOURCE VALIDATION
    // ==============================

    @Test
    void recordUsage_shouldRejectUnknownEngineer() {

        when(engineerRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                usageService.recordUsage(
                        999L, 1L, 100, 50, "Testing"
                )
        );

        verify(engineerRepository).findById(999L);
        verifyNoInteractions(modelRepository);
        verify(usageLogRepository, never()).save(any());
    }

    @Test
    void recordUsage_shouldRejectUnknownModel() {

        when(engineerRepository.findById(1L))
                .thenReturn(Optional.of(engineer));

        when(modelRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                usageService.recordUsage(
                        1L, 999L, 100, 50, "Testing"
                )
        );

        verify(usageLogRepository, never()).save(any());
    }

        @Test
        void updateUsage_shouldRejectUnknownUsage() {

        when(usageLogRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                usageService.updateUsage(
                        999L, 1L, 1L, 100, 50,
                        "Testing", LocalDateTime.now()
                )
        );

        verifyNoInteractions(engineerRepository, modelRepository);
        verify(usageLogRepository, never()).save(any());
        }

    // ==============================
    // ACTIVE STATUS VALIDATION
    // ==============================

    @Test
    void recordUsage_shouldRejectInactiveEngineer() {

        engineer.setActive(false);

        when(engineerRepository.findById(1L))
                .thenReturn(Optional.of(engineer));

        when(modelRepository.findById(1L))
                .thenReturn(Optional.of(model));

        assertThrows(IllegalArgumentException.class, () ->
                usageService.recordUsage(
                        1L, 1L, 100, 50, "Testing"
                )
        );

        verify(usageLogRepository, never()).save(any());
    }

    @Test
    void recordUsage_shouldRejectInactiveModel() {

        model.setActive(false);

        when(engineerRepository.findById(1L))
                .thenReturn(Optional.of(engineer));

        when(modelRepository.findById(1L))
                .thenReturn(Optional.of(model));

        assertThrows(IllegalArgumentException.class, () ->
                usageService.recordUsage(
                        1L, 1L, 100, 50, "Testing"
                )
        );

        verify(usageLogRepository, never()).save(any());
    }

    // ==============================
    // MONTHLY TOKEN CALCULATION
    // ==============================

    @Test
    void getMonthlyTokens_shouldUseCurrentMonthBoundaries() {

        LocalDate today = LocalDate.now();

        LocalDateTime expectedStart = today
                .withDayOfMonth(1)
                .atStartOfDay();

        LocalDateTime expectedEnd = today
                .withDayOfMonth(1)
                .plusMonths(1)
                .atStartOfDay();

        when(usageLogRepository.calculateMonthlyTokens(
                1L, expectedStart, expectedEnd
        )).thenReturn(5800L);

        Long result = usageService.getMonthlyTokens(1L);

        assertEquals(5800L, result);

        verify(usageLogRepository).calculateMonthlyTokens(
                1L, expectedStart, expectedEnd
        );
    }

    
    // ==============================
    // DELETE USAGE RECORD
    // =============================

        @Test
        void deleteUsage_shouldDeleteExistingRecord() {

        UsageLog existingUsage = new UsageLog(
                engineer, model, 100, 50, "Testing"
        );

        when(usageLogRepository.findById(10L))
                .thenReturn(Optional.of(existingUsage));

        usageService.deleteUsage(10L);

        verify(usageLogRepository).findById(10L);
        verify(usageLogRepository).delete(existingUsage);
        }

        @Test
        void deleteUsage_shouldRejectUnknownUsage() {

        when(usageLogRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                usageService.deleteUsage(999L)
        );

        verify(usageLogRepository, never()).delete(any(UsageLog.class));
        }
        
}
