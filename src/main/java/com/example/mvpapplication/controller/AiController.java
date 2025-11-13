package com.example.mvpapplication.controller;

import com.example.mvpapplication.dto.AiAssistRequest;
import com.example.mvpapplication.dto.AiAssistResponse;
import com.example.mvpapplication.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@Tag(name = "AI Assist")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/assist")
    @Operation(summary = "Forward prompt/context to Langflow and return the response")
    public ResponseEntity<AiAssistResponse> assist(@RequestBody AiAssistRequest request) {
        if (request == null || request.getPrompt() == null || request.getPrompt().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(aiService.assist(request));
    }
}
