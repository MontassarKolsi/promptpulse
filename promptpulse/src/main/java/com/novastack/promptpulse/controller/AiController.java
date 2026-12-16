package com.novastack.promptpulse.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.novastack.promptpulse.dto.AiAskRequest;
import com.novastack.promptpulse.dto.AiAskResponse;
import com.novastack.promptpulse.dto.ErrorResponse;
import com.novastack.promptpulse.service.AiAssistantService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import reactor.core.publisher.Flux;

@Tag(
    name = "AI Assistant",
    description = "Interact with the AI assistant for natural language processing and responses."
)
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiAssistantService aiAssistantService;

    public AiController(AiAssistantService aiAssistantService) {
        this.aiAssistantService = aiAssistantService;
    }

    @Operation(
        summary = "Ask the AI assistant",
        description = """
            Sends a question to the AI assistant and returns its response.
            The conversation ID identifies the conversation context.
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "AI response generated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = AiAskResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @PostMapping("/ask")
    public AiAskResponse ask(@RequestBody AiAskRequest request) {
        String answer = aiAssistantService.ask(
                request.question(),
                request.conversationId()
        );

        return new AiAskResponse(answer);
    }

    @Operation(
        summary = "Stream an AI response",
        description = """
            Sends a question to the AI assistant and streams the generated
            response incrementally using Server-Sent Events (SSE).
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "AI response stream established successfully",
            content = @Content(
                mediaType = MediaType.TEXT_EVENT_STREAM_VALUE,
                schema = @Schema(type = "string")
            )
        )
    })
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(
            @Parameter(description = "The question to send to the AI assistant", required = true)
            @RequestParam String question,

            @Parameter(description = "Identifier of the conversation", required = true)
            @RequestParam String conversationId) {

        return aiAssistantService.stream(question, conversationId);
    }
}
