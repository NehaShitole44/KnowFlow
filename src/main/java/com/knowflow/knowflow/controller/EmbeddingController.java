package com.knowflow.knowflow.controller;

import com.knowflow.knowflow.service.EmbeddingService;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Map;

@RestController
@RequestMapping("/api/embeddings")
public class EmbeddingController {

    private final EmbeddingService embeddingService;

    public EmbeddingController(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @GetMapping("/test")
    public Map<String, Object> testEmbedding(
            @RequestParam String text) {

        float[] vector = embeddingService.generateEmbedding(text);

        return Map.of(
                "dimension", vector.length,
                "firstTenValues",
                Arrays.copyOf(vector, Math.min(10, vector.length))
        );
    }
}