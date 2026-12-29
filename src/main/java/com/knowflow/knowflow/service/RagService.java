
package com.knowflow.knowflow.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RagService {

    private final ChatClient chatClient;
    private final SemanticSearchService semanticSearchService;
    private final ChatHistoryService chatHistoryService;

    public RagService(
            ChatClient.Builder chatClientBuilder,
            SemanticSearchService semanticSearchService,
            ChatHistoryService chatHistoryService) {

        this.chatClient = chatClientBuilder.build();
        this.semanticSearchService = semanticSearchService;
        this.chatHistoryService = chatHistoryService;
    }

    public Map<String, Object> askQuestion(
            String question, Long userId) {

        // Step 1: Retrieve only this user's relevant PDF chunks
        List<Map<String, Object>> results =
                semanticSearchService.search(question, 5, userId);

        if (results.isEmpty()) {
            return Map.of(
                    "answer",
                    "No relevant information was found in your uploaded documents.",
                    "sources",
                    List.of()
            );
        }

        // Step 2: Prepare document context
        StringBuilder context = new StringBuilder();
        List<Map<String, Object>> sources = new ArrayList<>();

        for (Map<String, Object> result : results) {

            context.append("\nDocument ID: ")
                    .append(result.get("document_id"));

            context.append("\nChunk Index: ")
                    .append(result.get("chunk_index"));

            context.append("\nContent: ")
                    .append(result.get("chunk_text"));

            context.append("\n--------------------\n");

            Map<String, Object> source = new LinkedHashMap<>();

            source.put("documentId", result.get("document_id"));
            source.put("fileName", result.get("file_name"));
            source.put("chunkIndex", result.get("chunk_index"));
            source.put("chunkId", result.get("id"));
            source.put("sourceText", result.get("chunk_text"));

            sources.add(source);
        }

        // Step 3: Ask Gemini to generate an answer
        String answer = chatClient.prompt()
                .system("""
                        You are KnowFlow, an AI document assistant.

                        Answer the user's question using only the
                        information provided in the document context.

                        If the answer is not available in the context,
                        clearly say that the uploaded documents do not
                        contain enough information.

                        Give clear and easy-to-understand answers.
                        Do not invent facts.
                        """)
                .user("""
                        Document Context:
                        %s

                        User Question:
                        %s
                        """.formatted(context, question))
                .call()
                .content();

        // Step 4: Save chat for the logged-in user
        chatHistoryService.saveChat(question, answer, userId);

        // Step 5: Return answer and source references
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("question", question);
        response.put("answer", answer);
        response.put("sources", sources);

        return response;
    }
}
