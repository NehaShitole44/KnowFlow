
package com.knowflow.knowflow.controller;

import com.knowflow.knowflow.service.RagService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/ask")
    public Map<String, Object> askQuestion(
            @RequestBody Map<String, String> request,
            HttpSession session) {

        String question = request.get("question");

        if (question == null || question.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Question cannot be empty!"
            );
        }

        // Get logged-in user's ID
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User is not logged in!"
            );
        }

        // Generate answer using only this user's documents
        return ragService.askQuestion(question, userId);
    }
}
