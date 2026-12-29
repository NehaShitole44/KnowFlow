
package com.knowflow.knowflow.service;

import com.knowflow.knowflow.entity.User;
import com.knowflow.knowflow.entity.Document;
import com.knowflow.knowflow.repository.DocumentRepository;
import com.knowflow.knowflow.repository.DocumentChunkRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentChunkRepository documentChunkRepository;
    private final TextChunkService textChunkService;

    public DocumentService(
            DocumentRepository documentRepository,
            DocumentChunkRepository documentChunkRepository,
            TextChunkService textChunkService) {

        this.documentRepository = documentRepository;
        this.documentChunkRepository = documentChunkRepository;
        this.textChunkService = textChunkService;
    }

    public Document uploadAndSave(MultipartFile file, User user) throws IOException {

        String extractedText;

        try (PDDocument pdf = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            extractedText = stripper.getText(pdf);
        }

        Document document = new Document(
        file.getOriginalFilename(),
        extractedText
         );

        document.setFileData(file.getBytes());
        document.setUser(user);

        Document savedDocument = documentRepository.save(document);

        // Automatically split and save PDF text into chunks
        textChunkService.createChunks(savedDocument);

        return savedDocument;
    }

    public List<Document> getAllDocuments(Long userId) {
    return documentRepository.findAllByUser_Id(userId);
}
    public Optional<Document> getDocumentById(Long id, Long userId) {
    return documentRepository.findByIdAndUser_Id(id, userId);
}

    // Delete document and its associated chunks and embeddings
    @Transactional
    public void deleteDocument(Long id) {

        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Document not found with ID: " + id
                ));

        // First delete all chunks and their embeddings
        documentChunkRepository.deleteByDocument_Id(id);

        // Then delete the document
        documentRepository.delete(document);
    }
}
