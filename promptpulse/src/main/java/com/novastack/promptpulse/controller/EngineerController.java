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
import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.service.EngineerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/engineers")
public class EngineerController {

    private final EngineerService engineerService;

    public EngineerController(EngineerService engineerService) {
        this.engineerService = engineerService;
    }

    @GetMapping
    public List<EngineerResponse> getAllEngineers() {
        return engineerService.getAllEngineers();
    }

    @PostMapping
    public ResponseEntity<EngineerResponse> createEngineer(
            @Valid @RequestBody EngineerRequest request) {

        EngineerResponse response =
                engineerService.createEngineer(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EngineerResponse> updateEngineer(
            @PathVariable Long id,
            @Valid @RequestBody EngineerRequest request) {

        return ResponseEntity.ok(
                engineerService.updateEngineer(id, request)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<EngineerResponse> updateEngineerStatus(
            @PathVariable Long id,
            @Valid @RequestBody EngineerStatusRequest request) {

        return ResponseEntity.ok(
                engineerService.updateEngineerStatus(id, request.active())
        );
    }

    @GetMapping("/{id}/quota")
    public QuotaResponse getEngineerQuota(@PathVariable Long id) {
        return engineerService.getQuota(id);
    }
}
