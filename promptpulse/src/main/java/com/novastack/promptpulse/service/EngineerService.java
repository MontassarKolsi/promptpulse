package com.novastack.promptpulse.service;

import com.novastack.promptpulse.dto.EngineerResponse;
import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.repository.EngineerRepository;
import org.springframework.stereotype.Service;
import com.novastack.promptpulse.exception.ResourceNotFoundException;

import java.util.List;

@Service
public class EngineerService {

    private final EngineerRepository engineerRepository;
    private final UsageService usageService;

    public EngineerService(
            EngineerRepository engineerRepository,
            UsageService usageService) {
        this.engineerRepository = engineerRepository;
        this.usageService = usageService;
    }

    public List<EngineerResponse> getAllEngineers() {
        return engineerRepository.findAll()
                .stream()
                .map(EngineerResponse::from)
                .toList();
    }

    public QuotaResponse getQuota(Long engineerId) {

        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() -> new ResourceNotFoundException("Engineer not found."));

        Long limit = engineer.getMonthlyTokenLimit().longValue();
        Long consumed = usageService.getMonthlyTokens(engineerId);

        Long remaining = Math.max(limit - consumed, 0L);

        double percentage = (consumed * 100.0) / limit;

        String status;

        if (percentage >= 100) {
            status = "Quota reached";
        } else if (percentage >= 80) {
            status = "Near limit";
        } else {
            status = "Normal";
        }

        return new QuotaResponse(
                engineer.getId(),
                engineer.getFullName(),
                limit,
                consumed,
                remaining,
                percentage,
                status
        );
    }
}
