package com.novastack.promptpulse.mcpserver.service;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.repository.EngineerRepository;

@Service
public class EngineerResolver {

    private static final double SIMILARITY_THRESHOLD = 0.80;
    private static final double AMBIGUITY_MARGIN = 0.04;

    private final EngineerRepository engineerRepository;

    public EngineerResolver(EngineerRepository engineerRepository) {
        this.engineerRepository = engineerRepository;
    }

    // =====================================================
    // RESOLUTION STATUS
    // =====================================================

    public enum Status {
        EXACT_MATCH,
        PARTIAL_MATCH,
        POSSIBLE_MATCH,
        AMBIGUOUS,
        NOT_FOUND
    }

    // =====================================================
    // RESOLUTION RESULT
    // =====================================================

    public record Resolution(
            Status status,
            List<Engineer> candidates
    ) {
        public Resolution {
            candidates = List.copyOf(candidates);
        }
    }

    // =====================================================
    // MAIN RESOLUTION METHOD
    // =====================================================

    public Resolution resolve(String input) {

        if (input == null || input.isBlank()) {
            return new Resolution(Status.NOT_FOUND, List.of());
        }

        String normalizedInput = normalize(input);

        List<Engineer> engineers = engineerRepository.findAll();

        // -------------------------------------------------
        // 1. Exact match
        // -------------------------------------------------

        List<Engineer> exactMatches = engineers.stream()
                .filter(engineer ->
                        normalize(engineer.getFullName())
                                .equals(normalizedInput))
                .toList();

        if (exactMatches.size() == 1) {
            return new Resolution(
                    Status.EXACT_MATCH,
                    exactMatches
            );
        }

        if (exactMatches.size() > 1) {
            return new Resolution(
                    Status.AMBIGUOUS,
                    exactMatches
            );
        }

        // -------------------------------------------------
        // 2. Partial-name match
        // -------------------------------------------------

        List<Engineer> partialMatches = engineers.stream()
                .filter(engineer ->
                        matchesPartialName(
                                normalizedInput,
                                normalize(engineer.getFullName())
                        ))
                .toList();

        if (!partialMatches.isEmpty()) {

            if (partialMatches.size() == 1) {
                return new Resolution(
                        Status.PARTIAL_MATCH,
                        partialMatches
                );
            }

            return new Resolution(
                    Status.AMBIGUOUS,
                    partialMatches
            );
        }

        // -------------------------------------------------
        // 3. Fuzzy matching (Levenshtein similarity)
        // -------------------------------------------------

        List<Match> fuzzyMatches = new ArrayList<>();

        for (Engineer engineer : engineers) {

            String normalizedName = normalize(engineer.getFullName());

            double similarity = calculateSimilarity(
                    normalizedInput,
                    normalizedName
            );

            if (similarity >= SIMILARITY_THRESHOLD) {
                fuzzyMatches.add(new Match(engineer, similarity));
            }
        }

        if (fuzzyMatches.isEmpty()) {
            return new Resolution(Status.NOT_FOUND, List.of());
        }

        // Highest similarity first
        fuzzyMatches.sort(
                Comparator.comparingDouble(Match::similarity)
                        .reversed()
        );

        double bestSimilarity = fuzzyMatches.get(0).similarity();

        List<Engineer> bestCandidates = fuzzyMatches.stream()
                .filter(match ->
                        bestSimilarity - match.similarity()
                                <= AMBIGUITY_MARGIN)
                .map(Match::engineer)
                .toList();

        if (bestCandidates.size() > 1) {
            return new Resolution(
                    Status.AMBIGUOUS,
                    bestCandidates
            );
        }

        return new Resolution(
                Status.POSSIBLE_MATCH,
                bestCandidates
        );
    }

    // =====================================================
    // NAME NORMALIZATION
    // =====================================================

    private String normalize(String value) {

        if (value == null) {
            return "";
        }

        String normalized = Normalizer.normalize(
                value,
                Normalizer.Form.NFD
        );

        return normalized
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", " ")
                .trim()
                .replaceAll("\\s+", " ");
    }

    // =====================================================
    // PARTIAL-NAME MATCHING
    // =====================================================

    private boolean matchesPartialName(
            String input,
            String fullName
    ) {

        // Direct substring match
        if (fullName.contains(input)) {
            return true;
        }

        // Every input word must exist in the engineer's name
        String[] inputWords = input.split("\\s+");

        for (String word : inputWords) {

            if (!fullName.contains(word)) {
                return false;
            }
        }

        return true;
    }

    // =====================================================
    // SIMILARITY CALCULATION
    // =====================================================

    private double calculateSimilarity(
            String first,
            String second
    ) {

        int maxLength = Math.max(
                first.length(),
                second.length()
        );

        if (maxLength == 0) {
            return 1.0;
        }

        int distance = levenshteinDistance(first, second);

        return 1.0 - (double) distance / maxLength;
    }

    // =====================================================
    // LEVENSHTEIN DISTANCE
    // =====================================================

    private int levenshteinDistance(
            String first,
            String second
    ) {

        int[][] dp = new int[
                first.length() + 1
        ][
                second.length() + 1
        ];

        for (int i = 0; i <= first.length(); i++) {
            dp[i][0] = i;
        }

        for (int j = 0; j <= second.length(); j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= first.length(); i++) {

            for (int j = 1; j <= second.length(); j++) {

                int cost = first.charAt(i - 1)
                        == second.charAt(j - 1) ? 0 : 1;

                dp[i][j] = Math.min(
                        Math.min(
                                dp[i - 1][j] + 1,
                                dp[i][j - 1] + 1
                        ),
                        dp[i - 1][j - 1] + cost
                );
            }
        }

        return dp[first.length()][second.length()];
    }

    // =====================================================
    // INTERNAL MATCH REPRESENTATION
    // =====================================================

    private record Match(
            Engineer engineer,
            double similarity
    ) {
    }
}
