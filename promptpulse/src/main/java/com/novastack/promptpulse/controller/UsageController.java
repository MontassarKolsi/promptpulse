
package com.novastack.promptpulse.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.novastack.promptpulse.dto.ErrorResponse;
import com.novastack.promptpulse.dto.UsageRequest;
import com.novastack.promptpulse.dto.UsageResponse;
import com.novastack.promptpulse.model.UsageLog;
import com.novastack.promptpulse.service.UsageService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(
    name = "Usages",
    description = "Token usage tracking"
)
@RestController
@RequestMapping("/api/usages")
public class UsageController {

    private final UsageService usageService;

    public UsageController(UsageService usageService) {
        this.usageService = usageService;
    }

    @Operation(
        summary = "Get all usage records",
        description = "Retrieves all recorded AI token usage entries."
    )
    @ApiResponse(responseCode = "200", description = "Usage records retrieved successfully")
    @GetMapping
    public List<UsageResponse> getAllUsages() {
        return usageService.getAllUsages();
    }

    @Operation(
        summary = "Record a usage entry",
        description = "Creates a usage record for an engineer and an AI model."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usage record created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid usage data or inactive engineer/model", content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = ErrorResponse.class)
        )),
        @ApiResponse(responseCode = "404", description = "Engineer or model not found", content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = ErrorResponse.class)
        ))
    })
    @PostMapping
    public ResponseEntity<UsageResponse> recordUsage(
            @RequestBody UsageRequest request) {

        UsageLog savedUsage = usageService.recordUsage(
                request.engineerId(),
                request.modelId(),
                request.inputTokens(),
                request.outputTokens(),
                request.purpose(),
                request.usedAt()
        );

        UsageResponse response = UsageResponse.from(savedUsage);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Operation(
        summary = "Update a usage record",
        description = "Updates an existing usage record using the supplied information."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usage record updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid usage data", content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = ErrorResponse.class)
        )),
        @ApiResponse(responseCode = "404", description = "Usage record, engineer, or model not found", content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = ErrorResponse.class)
        ))
    })
    @PutMapping("/{id}")
    public UsageResponse updateUsage(
            @PathVariable Long id,
            @RequestBody UsageRequest request) {

        UsageLog updatedUsage = usageService.updateUsage(
                id,
                request.engineerId(),
                request.modelId(),
                request.inputTokens(),
                request.outputTokens(),
                request.purpose(),
                request.usedAt()
        );

        return UsageResponse.from(updatedUsage);
    }

    @Operation(
        summary = "Delete a usage record",
        description = "Permanently deletes the usage record identified by its ID."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Usage record deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Usage record not found", content = @Content(
        mediaType = "application/json",
        schema = @Schema(implementation = ErrorResponse.class)
    ))
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUsage(@PathVariable Long id) {
        usageService.deleteUsage(id);
    }
}
