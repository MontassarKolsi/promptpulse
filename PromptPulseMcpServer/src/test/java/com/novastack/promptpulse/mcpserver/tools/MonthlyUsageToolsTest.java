package com.novastack.promptpulse.mcpserver.tools;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.repository.UsageLogRepository;
import com.novastack.promptpulse.mcpserver.service.EngineerResolver;
import com.novastack.promptpulse.mcpserver.service.EngineerResolver.Resolution;
import com.novastack.promptpulse.mcpserver.service.EngineerResolver.Status;

class MonthlyUsageToolsTest {

    private EngineerResolver engineerResolver;
    private UsageLogRepository usageLogRepository;
    private MonthlyUsageTools monthlyUsageTools;

    private Engineer engineer;

    private static final String ENGINEER_NAME = "Nour Ben Salem";
    private static final Long ENGINEER_ID = 42L;
    private static final Long MONTHLY_QUOTA = 10_000L;

    @BeforeEach
    void setUp() {

        engineerResolver = mock(EngineerResolver.class);
        usageLogRepository = mock(UsageLogRepository.class);

        monthlyUsageTools = new MonthlyUsageTools(
                engineerResolver,
                usageLogRepository
        );

        engineer = mock(Engineer.class);

        when(engineer.getId()).thenReturn(ENGINEER_ID);
        when(engineer.getFullName()).thenReturn(ENGINEER_NAME);
        when(engineer.getMonthlyTokenLimit()).thenReturn(MONTHLY_QUOTA);

        when(engineerResolver.resolve(ENGINEER_NAME))
                .thenReturn(new Resolution(
                        Status.EXACT_MATCH,
                        List.of(engineer)
                ));
    }

    // -----------------------------------------------------
    // 1. CONSUMED TOKENS
    // -----------------------------------------------------

    @Test
    void shouldReturnConsumedTokens() {

        mockConsumption(2_500L);

        String result = monthlyUsageTools
                .getMonthlyConsumedTokens(ENGINEER_NAME, null);

        assertTrue(result.contains(ENGINEER_NAME));
        assertTrue(result.contains("Consumed tokens: 2500"));
    }

    // -----------------------------------------------------
    // 2. MONTHLY QUOTA
    // -----------------------------------------------------

    @Test
    void shouldReturnMonthlyQuota() {

        String result = monthlyUsageTools
                .getMonthlyQuota(ENGINEER_NAME);

        assertTrue(result.contains(ENGINEER_NAME));
        assertTrue(result.contains("Monthly quota: 10000"));

        verifyNoInteractions(usageLogRepository);
    }

    // -----------------------------------------------------
    // 3. REMAINING TOKENS
    // -----------------------------------------------------

    @Test
    void shouldCalculateRemainingTokens() {

        mockConsumption(2_500L);

        String result = monthlyUsageTools
                .getMonthlyRemainingTokens(ENGINEER_NAME);

        assertTrue(result.contains("Remaining tokens: 7500"));
    }

    @Test
    void shouldNotReturnNegativeRemainingTokens() {

        mockConsumption(12_000L);

        String result = monthlyUsageTools
                .getMonthlyRemainingTokens(ENGINEER_NAME);

        assertTrue(result.contains("Remaining tokens: 0"));
    }

    // -----------------------------------------------------
    // 4. USAGE STATUS
    // -----------------------------------------------------

    @Test
    void shouldReturnNormalWhenUsageIsBelow80Percent() {

        mockConsumption(7_999L);

        String result = monthlyUsageTools
                .getMonthlyUsageStatus(ENGINEER_NAME);

        assertTrue(result.contains("Usage status: NORMAL"));
    }

    @Test
    void shouldReturnNearLimitAt80Percent() {

        mockConsumption(8_000L);

        String result = monthlyUsageTools
                .getMonthlyUsageStatus(ENGINEER_NAME);

        assertTrue(result.contains("Usage status: NEAR LIMIT"));
    }

    @Test
    void shouldReturnQuotaReachedAt100Percent() {

        mockConsumption(10_000L);

        String result = monthlyUsageTools
                .getMonthlyUsageStatus(ENGINEER_NAME);

        assertTrue(result.contains("Usage status: QUOTA REACHED"));
    }

    @Test
    void shouldReturnQuotaReachedWhenUsageExceedsQuota() {

        mockConsumption(12_000L);

        String result = monthlyUsageTools
                .getMonthlyUsageStatus(ENGINEER_NAME);

        assertTrue(result.contains("Usage status: QUOTA REACHED"));
    }

    // -----------------------------------------------------
    // 5. NULL CONSUMPTION
    // -----------------------------------------------------

    @Test
    void shouldTreatNullConsumptionAsZero() {

        mockConsumption(null);

        String result = monthlyUsageTools
                .getMonthlyConsumedTokens(ENGINEER_NAME, null);

        assertTrue(result.contains("Consumed tokens: 0"));
    }

    // -----------------------------------------------------
    // 6. NAME RESOLUTION SECURITY
    // -----------------------------------------------------

    @Test
    void shouldRejectPartialEngineerMatch() {

        when(engineerResolver.resolve("Nour"))
                .thenReturn(new Resolution(
                        Status.PARTIAL_MATCH,
                        List.of(engineer)
                ));

        assertThrows(
                IllegalArgumentException.class,
                () -> monthlyUsageTools.getMonthlyConsumedTokens("Nour", null)
        );

        verifyNoInteractions(usageLogRepository);
    }

    @Test
    void shouldRejectAmbiguousEngineerMatch() {

        Engineer anotherEngineer = mock(Engineer.class);

        when(anotherEngineer.getFullName())
                .thenReturn("Nour Trabelsi");

        when(engineerResolver.resolve("Nour"))
                .thenReturn(new Resolution(
                        Status.AMBIGUOUS,
                        List.of(engineer, anotherEngineer)
                ));

        assertThrows(
                IllegalArgumentException.class,
                () -> monthlyUsageTools.getMonthlyQuota("Nour")
        );

        verifyNoInteractions(usageLogRepository);
    }

    @Test
    void shouldRejectUnknownEngineer() {

        when(engineerResolver.resolve("Unknown Person"))
                .thenReturn(new Resolution(
                        Status.NOT_FOUND,
                        List.of()
                ));

        assertThrows(
                IllegalArgumentException.class,
                () -> monthlyUsageTools.getMonthlyConsumedTokens(
                        "Unknown Person",
                        null
                )
        );

        verifyNoInteractions(usageLogRepository);
    }

        @Test
        void shouldReturnConsumedTokensForSpecifiedMonth() {

        YearMonth requestedMonth = YearMonth.of(2026, 11);

        LocalDateTime start = requestedMonth
                .atDay(1)
                .atStartOfDay();

        LocalDateTime end = requestedMonth
                .plusMonths(1)
                .atDay(1)
                .atStartOfDay();

        when(usageLogRepository.sumTokensForEngineer(
                ENGINEER_ID,
                start,
                end
        )).thenReturn(3_200L);

        String result = monthlyUsageTools.getMonthlyConsumedTokens(
                ENGINEER_NAME,
                "2026-11"
        );

        assertTrue(result.contains("Month: 2026-11"));
        assertTrue(result.contains("Consumed tokens: 3200"));

        org.mockito.Mockito.verify(usageLogRepository).sumTokensForEngineer(
                ENGINEER_ID,
                start,
                end
        );
        }

        @Test
        void shouldUseCurrentMonthWhenMonthIsNotSpecified() {

        YearMonth currentMonth = YearMonth.now();

        LocalDateTime start = currentMonth
                .atDay(1)
                .atStartOfDay();

        LocalDateTime end = currentMonth
                .plusMonths(1)
                .atDay(1)
                .atStartOfDay();

        when(usageLogRepository.sumTokensForEngineer(
                ENGINEER_ID,
                start,
                end
        )).thenReturn(2_500L);

        String result = monthlyUsageTools.getMonthlyConsumedTokens(
                ENGINEER_NAME,
                null
        );

        assertTrue(result.contains("Month: " + currentMonth));
        assertTrue(result.contains("Consumed tokens: 2500"));
        }

        @Test
        void shouldRejectInvalidMonthFormat() {

        assertThrows(
                IllegalArgumentException.class,
                () -> monthlyUsageTools.getMonthlyConsumedTokens(
                        ENGINEER_NAME,
                        "November 2026"
                )
        );

        verifyNoInteractions(usageLogRepository);
        }

    // -----------------------------------------------------
    // TEST HELPERS
    // -----------------------------------------------------

    private void mockConsumption(Long consumed) {

        when(usageLogRepository.sumTokensForEngineer(
                eq(ENGINEER_ID),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(consumed);
    }
}
