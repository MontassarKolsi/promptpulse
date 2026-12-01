package com.novastack.promptpulse.service;

import com.novastack.promptpulse.dto.ModelResponse;
import com.novastack.promptpulse.repository.LlmModelRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ModelService {

    private final LlmModelRepository modelRepository;

    public ModelService(LlmModelRepository modelRepository) {
        this.modelRepository = modelRepository;
    }

    public List<ModelResponse> getAllModels() {
        return modelRepository.findAll()
                .stream()
                .map(ModelResponse::from)
                .toList();
    }
}
