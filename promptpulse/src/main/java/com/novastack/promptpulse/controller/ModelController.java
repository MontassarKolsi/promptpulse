package com.novastack.promptpulse.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.novastack.promptpulse.dto.ModelRequest;
import com.novastack.promptpulse.dto.ModelResponse;
import com.novastack.promptpulse.dto.ModelStatusRequest;
import com.novastack.promptpulse.service.ModelService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/models")
public class ModelController {

    private final ModelService modelService;

    public ModelController(ModelService modelService) {
        this.modelService = modelService;
    }

    @GetMapping
    public List<ModelResponse> getAllModels() {
        return modelService.getAllModels();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ModelResponse createModel(@Valid @RequestBody ModelRequest request) {
        return modelService.createModel(request);
    }

    @PatchMapping("/{id}/status")
    public ModelResponse updateModelStatus(
            @PathVariable Long id,
            @Valid @RequestBody ModelStatusRequest request
    ) {
        return modelService.updateModelStatus(id, request.active());
    }
}