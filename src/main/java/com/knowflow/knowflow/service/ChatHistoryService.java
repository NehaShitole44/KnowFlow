
package com.knowflow.knowflow.service;

import com.knowflow.knowflow.entity.ChatHistory;
import com.knowflow.knowflow.entity.User;
import com.knowflow.knowflow.repository.ChatHistoryRepository;
import com.knowflow.knowflow.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatHistoryService {

    private final ChatHistoryRepository chatHistoryRepository;
    private final UserRepository userRepository;

    public ChatHistoryService(
            ChatHistoryRepository chatHistoryRepository,
            UserRepository userRepository) {

        this.chatHistoryRepository = chatHistoryRepository;
        this.userRepository = userRepository;
    }

    // Save chat for a particular user
    public ChatHistory saveChat(
            String question, String answer, Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found!"));

        ChatHistory chatHistory =
                new ChatHistory(question, answer, user);

        return chatHistoryRepository.save(chatHistory);
    }

    // Get only this user's chat history
    public List<ChatHistory> getAllChats(Long userId) {
        return chatHistoryRepository
                .findAllByUser_IdOrderByCreatedAtDesc(userId);
    }

    // Delete only this user's chat history
    public void deleteAllChats(Long userId) {
        chatHistoryRepository.deleteAllChatsByUserId(userId);
    }
}
