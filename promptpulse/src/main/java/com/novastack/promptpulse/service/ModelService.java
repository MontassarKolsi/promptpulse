package com.novastack.promptpulse.service;

import com.novastack.promptpulse.model.LlmModel;
import com.novastack.promptpulse.repository.LlmModelRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ModelService {

    private final LlmModelRepository modelRepository;

    public ModelService(LlmModelRepository modelRepository) {
        this.modelRepository = modelRepository;
    }

    public List<LlmModel> getAllModels() {
        return modelRepository.findAll();
    }

    public LlmModel getModelById(Long id) {
        return modelRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Model not found with ID: " + id));
    }

    public LlmModel saveModel(LlmModel model) {
        return modelRepository.save(model);
    }
}
