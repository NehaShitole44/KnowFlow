
package com.knowflow.knowflow.controller;

import com.knowflow.knowflow.service.ChatHistoryService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat/history")
public class ChatHistoryController {

    private final ChatHistoryService chatHistoryService;

    public ChatHistoryController(
            ChatHistoryService chatHistoryService) {

        this.chatHistoryService = chatHistoryService;
    }

    @GetMapping
    public List<Map<String, Object>> getChatHistory(
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User is not logged in!"
            );
        }

        return chatHistoryService.getAllChats(userId)
                .stream()
                .map(chat -> Map.<String, Object>of(
                        "id", chat.getId(),
                        "question", chat.getQuestion(),
                        "answer", chat.getAnswer(),
                        "createdAt", chat.getCreatedAt()
                ))
                .toList();
    }

    @DeleteMapping
    public String deleteChatHistory(HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User is not logged in!"
            );
        }

        chatHistoryService.deleteAllChats(userId);

        return "Chat history deleted successfully!";
    }
}
