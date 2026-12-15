package com.novastack.promptpulse.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novastack.promptpulse.dto.EngineerRequest;
import com.novastack.promptpulse.dto.EngineerResponse;
import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.exception.ResourceNotFoundException;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.repository.EngineerRepository;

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

    @Transactional
    public EngineerResponse createEngineer(EngineerRequest request) {

        Engineer engineer = new Engineer(
                request.fullName().trim(),
                request.team().trim(),
                request.monthlyTokenLimit(),
                true
        );

        Engineer savedEngineer = engineerRepository.save(engineer);

        return EngineerResponse.from(savedEngineer);
    }

    @Transactional
    public EngineerResponse updateEngineer(
            Long engineerId,
            EngineerRequest request) {

        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Engineer not found."));

        engineer.setFullName(request.fullName().trim());
        engineer.setTeam(request.team().trim());
        engineer.setMonthlyTokenLimit(request.monthlyTokenLimit());

        Engineer updatedEngineer = engineerRepository.save(engineer);

        return EngineerResponse.from(updatedEngineer);
    }

    @Transactional
    public EngineerResponse updateEngineerStatus(
            Long engineerId,
            boolean active) {

        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Engineer not found."));

        engineer.setActive(active);

        Engineer updatedEngineer = engineerRepository.save(engineer);

        return EngineerResponse.from(updatedEngineer);
    }

    public QuotaResponse getQuota(Long engineerId) {

        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Engineer not found."));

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
