package com.novastack.promptpulse.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novastack.promptpulse.dto.UsageResponse;
import com.novastack.promptpulse.exception.ResourceNotFoundException;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.model.LlmModel;
import com.novastack.promptpulse.model.UsageLog;
import com.novastack.promptpulse.repository.EngineerRepository;
import com.novastack.promptpulse.repository.LlmModelRepository;
import com.novastack.promptpulse.repository.UsageLogRepository;

@Service
public class UsageService {

    private final UsageLogRepository usageLogRepository;
    private final EngineerRepository engineerRepository;
    private final LlmModelRepository modelRepository;

    public UsageService(
            UsageLogRepository usageLogRepository,
            EngineerRepository engineerRepository,
            LlmModelRepository modelRepository) {

        this.usageLogRepository = usageLogRepository;
        this.engineerRepository = engineerRepository;
        this.modelRepository = modelRepository;
    }

    @Transactional(readOnly = true)
    public List<UsageResponse> getAllUsages() {
        return usageLogRepository.findAll()
               .stream()
               .map(UsageResponse::from)
               .toList();
    }

    @Transactional
    public UsageLog recordUsage(
            Long engineerId,
            Long modelId,
            Integer inputTokens,
            Integer outputTokens,
            String purpose) {

        return recordUsage(
                engineerId,
                modelId,
                inputTokens,
                outputTokens,
                purpose,
                null
        );
    }

    @Transactional
    public UsageLog recordUsage(
            Long engineerId,
            Long modelId,
            Integer inputTokens,
            Integer outputTokens,
            String purpose,
            LocalDateTime usedAt) {

        // Validate inputs.
        if (engineerId == null || modelId == null) {
            throw new IllegalArgumentException("Engineer ID and model ID are required.");
        }

        if (inputTokens == null || outputTokens == null ||
                inputTokens < 0 || outputTokens < 0) {
            throw new IllegalArgumentException("Token counts must be non-negative.");
        }

        if (purpose == null || purpose.isBlank()) {
            throw new IllegalArgumentException("Purpose is required.");
        }

        // Find engineer.
        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Engineer not found."));

        // Find model.
        LlmModel model = modelRepository.findById(modelId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Model not found."));

        // Check whether both are active.
        if (!engineer.isActive()) {
            throw new IllegalArgumentException("Engineer is inactive.");
        }

        if (!model.isActive()) {
            throw new IllegalArgumentException("Model is inactive.");
        }

        // Create and save usage record.
        UsageLog usage = new UsageLog(
                engineer,
                model,
                inputTokens,
                outputTokens,
                purpose
        );

        if (usedAt != null) {
            usage.setUsedAt(usedAt);
        }

        return usageLogRepository.save(usage);
    }

    public Long getMonthlyTokens(Long engineerId) {

        LocalDate today = LocalDate.now();

        LocalDateTime start = today
                .withDayOfMonth(1)
                .atStartOfDay();

        LocalDateTime end = today
                .withDayOfMonth(1)
                .plusMonths(1)
                .atStartOfDay();

        return usageLogRepository.calculateMonthlyTokens(
                engineerId,
                start,
                end
        );
    }
}