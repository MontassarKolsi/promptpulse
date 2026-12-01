package com.novastack.promptpulse.service;

import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.repository.EngineerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EngineerService {

    private final EngineerRepository engineerRepository;

    public EngineerService(EngineerRepository engineerRepository) {
        this.engineerRepository = engineerRepository;
    }

    public List<Engineer> getAllEngineers() {
        return engineerRepository.findAll();
    }

    public Engineer getEngineerById(Long id) {
        return engineerRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Engineer not found with ID: " + id));
    }

    public Engineer saveEngineer(Engineer engineer) {
        return engineerRepository.save(engineer);
    }
}
