package com.novastack.promptpulse.controller;

import com.novastack.promptpulse.dto.UsageResponse;
import com.novastack.promptpulse.service.UsageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
}
