package com.novastack.promptpulse.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novastack.promptpulse.dto.ModelRequest;
import com.novastack.promptpulse.dto.ModelResponse;
import com.novastack.promptpulse.exception.ResourceNotFoundException;
import com.novastack.promptpulse.model.LlmModel;
import com.novastack.promptpulse.repository.LlmModelRepository;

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

    @Transactional
    public ModelResponse createModel(ModelRequest request) {

        LlmModel model = new LlmModel(
                request.provider().trim(),
                request.modelName().trim(),
                true
        );

        LlmModel savedModel = modelRepository.save(model);

        return ModelResponse.from(savedModel);
    }

    @Transactional
    public ModelResponse updateModelStatus(Long modelId, boolean active) {
        LlmModel model = modelRepository.findById(modelId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Model not found."));

        model.setActive(active);

        LlmModel updatedModel = modelRepository.save(model);

        return ModelResponse.from(updatedModel);
    }
}