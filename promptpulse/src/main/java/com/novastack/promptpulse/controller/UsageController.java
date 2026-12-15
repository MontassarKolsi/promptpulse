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

import com.novastack.promptpulse.dto.UsageRequest;
import com.novastack.promptpulse.dto.UsageResponse;
import com.novastack.promptpulse.model.UsageLog;
import com.novastack.promptpulse.service.UsageService;

@RestController
@RequestMapping("/api/usages")
public class UsageController {

    private final UsageService usageService;

    public UsageController(UsageService usageService) {
        this.usageService = usageService;
    }

    @GetMapping
    public List<UsageResponse> getAllUsages() {
        return usageService.getAllUsages();
    }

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

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUsage(@PathVariable Long id) {
        usageService.deleteUsage(id);
    }
}
