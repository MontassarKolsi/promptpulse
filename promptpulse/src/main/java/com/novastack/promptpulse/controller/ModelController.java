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

import com.novastack.promptpulse.dto.ErrorResponse;
import com.novastack.promptpulse.dto.ModelRequest;
import com.novastack.promptpulse.dto.ModelResponse;
import com.novastack.promptpulse.dto.ModelStatusRequest;
import com.novastack.promptpulse.service.ModelService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(
    name = "Models",
    description = "Manage AI models and their configurations."
)
@RestController
@RequestMapping("/api/models")
public class ModelController {

    private final ModelService modelService;

    public ModelController(ModelService modelService) {
        this.modelService = modelService;
    }

    @Operation(
        summary = "Get all AI models",
        description = "Retrieves all registered AI models and their current status."
    )
    @ApiResponse(responseCode = "200", description = "Models retrieved successfully")
    @GetMapping
    public List<ModelResponse> getAllModels() {
        return modelService.getAllModels();
    }

    @Operation(
        summary = "Create an AI model",
        description = "Registers a new AI model using its provider and model name."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "AI model created successfully"),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid model information",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ModelResponse createModel(@Valid @RequestBody ModelRequest request) {
        return modelService.createModel(request);
    }

    @Operation(
        summary = "Update AI model status",
        description = "Activates or deactivates an AI model."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "AI model status updated successfully"),
        @ApiResponse(
            responseCode = "404",
            description = "AI model not found",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request or validation error",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @PatchMapping("/{id}/status")
    public ModelResponse updateModelStatus(
            @PathVariable Long id,
            @Valid @RequestBody ModelStatusRequest request) {

        return modelService.updateModelStatus(id, request.active());
    }
}
