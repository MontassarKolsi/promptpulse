package com.novastack.promptpulse.mcpserver.service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.repository.EngineerRepository;
import com.novastack.promptpulse.mcpserver.service.EngineerResolver.Resolution;
import com.novastack.promptpulse.mcpserver.service.EngineerResolver.Status;

class EngineerResolverTest {

    private EngineerRepository engineerRepository;
    private EngineerResolver engineerResolver;

    @BeforeEach
    void setUp() {
        engineerRepository = mock(EngineerRepository.class);
        engineerResolver = new EngineerResolver(engineerRepository);
    }

    // -----------------------------------------------------
    // 1. EXACT MATCH
    // -----------------------------------------------------

    @Test
    void shouldFindEngineerWithExactName() {

        Engineer engineer = engineer("Nour Ben Salem");

        when(engineerRepository.findAll())
                .thenReturn(List.of(engineer));

        Resolution result = engineerResolver.resolve("Nour Ben Salem");

        assertEquals(Status.EXACT_MATCH, result.status());
        assertEquals(1, result.candidates().size());
        assertSame(engineer, result.candidates().get(0));
    }

    // -----------------------------------------------------
    // 2. CASE AND WHITESPACE NORMALIZATION
    // -----------------------------------------------------

    @Test
    void shouldIgnoreCaseAndExtraSpaces() {

        Engineer engineer = engineer("Nour Ben Salem");

        when(engineerRepository.findAll())
                .thenReturn(List.of(engineer));

        Resolution result = engineerResolver.resolve("  NOUR   BEN SALEM  ");

        assertEquals(Status.EXACT_MATCH, result.status());
        assertSame(engineer, result.candidates().get(0));
    }

    // -----------------------------------------------------
    // 3. ACCENT NORMALIZATION
    // -----------------------------------------------------

    @Test
    void shouldIgnoreAccents() {

        Engineer engineer = engineer("Élodie Martin");

        when(engineerRepository.findAll())
                .thenReturn(List.of(engineer));

        Resolution result = engineerResolver.resolve("Elodie Martin");

        assertEquals(Status.EXACT_MATCH, result.status());
        assertSame(engineer, result.candidates().get(0));
    }

    // -----------------------------------------------------
    // 4. PARTIAL MATCH
    // -----------------------------------------------------

    @Test
    void shouldFindEngineerUsingPartialName() {

        Engineer nour = engineer("Nour Ben Salem");
        Engineer ahmed = engineer("Ahmed Trabelsi");

        when(engineerRepository.findAll())
                .thenReturn(List.of(nour, ahmed));

        Resolution result = engineerResolver.resolve("Nour");

        assertEquals(Status.PARTIAL_MATCH, result.status());
        assertEquals(1, result.candidates().size());
        assertSame(nour, result.candidates().get(0));
    }

    // -----------------------------------------------------
    // 5. AMBIGUOUS PARTIAL MATCH
    // -----------------------------------------------------

    @Test
    void shouldReturnAmbiguousWhenMultipleEngineersMatch() {

        Engineer ali1 = engineer("Ali Mansour");
        Engineer ali2 = engineer("Ali Ben Salem");

        when(engineerRepository.findAll())
                .thenReturn(List.of(ali1, ali2));

        Resolution result = engineerResolver.resolve("Ali");

        assertEquals(Status.AMBIGUOUS, result.status());
        assertEquals(2, result.candidates().size());
    }

    // -----------------------------------------------------
    // 6. FUZZY MATCH
    // -----------------------------------------------------

    @Test
    void shouldFindEngineerDespiteSpellingMistake() {

        Engineer nour = engineer("Nour Ben Salem");
        Engineer ahmed = engineer("Ahmed Trabelsi");

        when(engineerRepository.findAll())
                .thenReturn(List.of(nour, ahmed));

        Resolution result = engineerResolver.resolve("Nour Ben Salim");

        assertEquals(Status.POSSIBLE_MATCH, result.status());
        assertEquals(1, result.candidates().size());
        assertSame(nour, result.candidates().get(0));
    }

    // -----------------------------------------------------
    // 7. ENGINEER NOT FOUND
    // -----------------------------------------------------

    @Test
    void shouldReturnNotFoundForUnknownEngineer() {

        Engineer nour = engineer("Nour Ben Salem");

        when(engineerRepository.findAll())
                .thenReturn(List.of(nour));

        Resolution result = engineerResolver.resolve("John Smith");

        assertEquals(Status.NOT_FOUND, result.status());
        assertTrue(result.candidates().isEmpty());
    }

    // -----------------------------------------------------
    // 8. EMPTY OR NULL INPUT
    // -----------------------------------------------------

    @Test
    void shouldReturnNotFoundForEmptyInput() {

        Resolution result = engineerResolver.resolve("   ");

        assertEquals(Status.NOT_FOUND, result.status());
        assertTrue(result.candidates().isEmpty());

        verifyNoInteractions(engineerRepository);
    }

    @Test
    void shouldReturnNotFoundForNullInput() {

        Resolution result = engineerResolver.resolve(null);

        assertEquals(Status.NOT_FOUND, result.status());
        assertTrue(result.candidates().isEmpty());

        verifyNoInteractions(engineerRepository);
    }

    // -----------------------------------------------------
    // TEST HELPER
    // -----------------------------------------------------

    private Engineer engineer(String fullName) {

        Engineer engineer = mock(Engineer.class);

        when(engineer.getFullName()).thenReturn(fullName);

        return engineer;
    }
}
