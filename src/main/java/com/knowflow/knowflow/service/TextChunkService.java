
package com.knowflow.knowflow.service;

import com.knowflow.knowflow.entity.Document;
import com.knowflow.knowflow.entity.DocumentChunk;
import com.knowflow.knowflow.repository.DocumentChunkRepository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

@Service
public class TextChunkService {

    private static final int CHUNK_SIZE = 500;
    private static final int OVERLAP = 100;

    private final DocumentChunkRepository chunkRepository;
    private final EmbeddingService embeddingService;
    private final JdbcTemplate jdbcTemplate;

    public TextChunkService(
            DocumentChunkRepository chunkRepository,
            EmbeddingService embeddingService,
            JdbcTemplate jdbcTemplate) {

        this.chunkRepository = chunkRepository;
        this.embeddingService = embeddingService;
        this.jdbcTemplate = jdbcTemplate;
    }

    public void createChunks(Document document) {

        String text = document.getExtractedText();

        if (text == null || text.isBlank()) {
            return;
        }

        List<DocumentChunk> chunks = new ArrayList<>();

        int start = 0;
        int chunkIndex = 1;

        while (start < text.length()) {

            int end = Math.min(start + CHUNK_SIZE, text.length());

            if (end < text.length()) {
                int lastSpace = text.lastIndexOf(' ', end);

                if (lastSpace > start) {
                    end = lastSpace;
                }
            }

            String chunkText = text.substring(start, end).trim();

            if (!chunkText.isEmpty()) {
                chunks.add(new DocumentChunk(
                        document,
                        chunkIndex,
                        chunkText
                ));

                chunkIndex++;
            }

            if (end >= text.length()) {
                break;
            }

            start = Math.max(start + 1, end - OVERLAP);
        }

        List<DocumentChunk> savedChunks =
                chunkRepository.saveAll(chunks);

        for (DocumentChunk chunk : savedChunks) {

            float[] vector =
                    embeddingService.generateEmbedding(
                            chunk.getChunkText()
                    );

            String vectorString = Arrays.toString(vector);

            jdbcTemplate.update(
                    "UPDATE document_chunks SET embedding = CAST(? AS vector) WHERE id = ?",
                    vectorString,
                    chunk.getId()
            );
        }
    }

    public List<DocumentChunk> getChunksByDocumentId(Long documentId) {

        return chunkRepository
                .findByDocument_IdOrderByChunkIndexAsc(documentId);
    }
}
