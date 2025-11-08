package com.example.clientai.controller;

import com.example.clientai.dto.AiSuggestionRequest;
import com.example.clientai.dto.AiSuggestionResponse;
import com.example.clientai.service.AiSuggestionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiSuggestionController {

    private final AiSuggestionService aiSuggestionService;

    public AiSuggestionController(AiSuggestionService aiSuggestionService) {
        this.aiSuggestionService = aiSuggestionService;
    }

    @PostMapping("/suggest-financial-plan")
    public Mono<ResponseEntity<AiSuggestionResponse>> suggestFinancialPlan(
            @Valid @RequestBody AiSuggestionRequest request) {
        return aiSuggestionService.getFinancialSuggestion(request)
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.internalServerError().build());
    }

    @PostMapping("/draft-client-communication")
    public Mono<ResponseEntity<AiSuggestionResponse>> draftClientCommunication(
            @Valid @RequestBody AiSuggestionRequest request) {
        return aiSuggestionService.draftClientCommunication(request)
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.internalServerError().build());
    }
}