
package com.knowflow.knowflow.repository;

import com.knowflow.knowflow.entity.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentChunkRepository
        extends JpaRepository<DocumentChunk, Long> {

    List<DocumentChunk> findByDocument_IdOrderByChunkIndexAsc(Long documentId);

    // Delete all chunks belonging to a document
    void deleteByDocument_Id(Long documentId);
}
