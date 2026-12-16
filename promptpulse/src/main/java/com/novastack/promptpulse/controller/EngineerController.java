package com.novastack.promptpulse.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.novastack.promptpulse.dto.EngineerRequest;
import com.novastack.promptpulse.dto.EngineerResponse;
import com.novastack.promptpulse.dto.EngineerStatusRequest;
import com.novastack.promptpulse.dto.ErrorResponse;
import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.service.EngineerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(
    name = "Engineers",
    description = "Manage engineers, their status, and monthly token quotas."
)
@RestController
@RequestMapping("/api/engineers")
public class EngineerController {

    private final EngineerService engineerService;

    public EngineerController(EngineerService engineerService) {
        this.engineerService = engineerService;
    }

    @Operation(
        summary = "Get all engineers",
        description = "Retrieves all registered engineers and their current status."
    )
    @ApiResponse(responseCode = "200", description = "Engineers retrieved successfully")
    @GetMapping
    public List<EngineerResponse> getAllEngineers() {
        return engineerService.getAllEngineers();
    }

    @Operation(
        summary = "Create an engineer",
        description = "Registers a new engineer with a name, team, and monthly token limit."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Engineer created successfully"),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid engineer information",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @PostMapping
    public ResponseEntity<EngineerResponse> createEngineer(
            @Valid @RequestBody EngineerRequest request) {

        EngineerResponse response = engineerService.createEngineer(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Operation(
        summary = "Update an engineer",
        description = "Updates an engineer's name, team, and monthly token limit."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Engineer updated successfully"),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid engineer information",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Engineer not found",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @PutMapping("/{id}")
    public ResponseEntity<EngineerResponse> updateEngineer(
            @PathVariable Long id,
            @Valid @RequestBody EngineerRequest request) {

        return ResponseEntity.ok(
                engineerService.updateEngineer(id, request)
        );
    }

    @Operation(
        summary = "Update engineer status",
        description = "Activates or deactivates an engineer."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Engineer status updated successfully"),
        @ApiResponse(
            responseCode = "404",
            description = "Engineer not found",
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
    public ResponseEntity<EngineerResponse> updateEngineerStatus(
            @PathVariable Long id,
            @Valid @RequestBody EngineerStatusRequest request) {

        return ResponseEntity.ok(
                engineerService.updateEngineerStatus(id, request.active())
        );
    }

    @Operation(
        summary = "Get engineer quota",
        description = "Retrieves an engineer's monthly token limit, consumption, remaining tokens, and usage status."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Engineer quota retrieved successfully"),
        @ApiResponse(
            responseCode = "404",
            description = "Engineer not found",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @GetMapping("/{id}/quota")
    public QuotaResponse getEngineerQuota(@PathVariable Long id) {
        return engineerService.getQuota(id);
    }
}
