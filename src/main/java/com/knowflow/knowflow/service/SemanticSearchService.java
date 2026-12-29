
package com.knowflow.knowflow.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class SemanticSearchService {

    private final JdbcTemplate jdbcTemplate;
    private final EmbeddingService embeddingService;

    // Maximum allowed cosine distance
    private static final double MAX_DISTANCE = 0.45;

    public SemanticSearchService(
            JdbcTemplate jdbcTemplate,
            EmbeddingService embeddingService) {

        this.jdbcTemplate = jdbcTemplate;
        this.embeddingService = embeddingService;
    }

    public List<Map<String, Object>> search(
            String question, int topK, Long userId) {

        // Generate embedding for the user's question
        float[] queryVector =
                embeddingService.generateEmbedding(question);

        String vectorString = Arrays.toString(queryVector);

        // Retrieve only relevant chunks belonging to the logged-in user
        String sql = """
        SELECT
            dc.id,
            dc.document_id,
            d.file_name,
            dc.chunk_index,
            dc.chunk_text,
            dc.embedding <=> CAST(? AS vector) AS distance
        FROM document_chunks dc
        JOIN documents d ON d.id = dc.document_id
        WHERE dc.embedding IS NOT NULL
          AND d.user_id = ?
          AND dc.embedding <=> CAST(? AS vector) <= ?
        ORDER BY dc.embedding <=> CAST(? AS vector)
        LIMIT ?
        """;

        return jdbcTemplate.queryForList(
                sql,
                vectorString,
                userId,
                vectorString,
                MAX_DISTANCE,
                vectorString,
                topK
        );
    }
}
