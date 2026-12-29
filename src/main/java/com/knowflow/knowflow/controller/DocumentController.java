
package com.knowflow.knowflow.controller;

import com.knowflow.knowflow.entity.Document;
import com.knowflow.knowflow.entity.DocumentChunk;
import com.knowflow.knowflow.entity.User;
import com.knowflow.knowflow.service.DocumentService;
import com.knowflow.knowflow.service.TextChunkService;
import com.knowflow.knowflow.service.UserService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ContentDisposition;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final TextChunkService textChunkService;
    private final UserService userService;

    public DocumentController(
            DocumentService documentService,
            TextChunkService textChunkService,
            UserService userService) {

        this.documentService = documentService;
        this.textChunkService = textChunkService;
        this.userService = userService;
    }

    // Upload PDF for logged-in user
    @PostMapping(
        value = "/upload",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Document uploadDocument(
            @RequestParam("file") MultipartFile file,
            HttpSession session) throws IOException {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("Please upload a PDF file!");
        }

        if (file.getSize() > 25 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "PDF size must not exceed 25 MB!");
        }

        if (file.getOriginalFilename() == null ||
                !file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException(
                    "Only PDF files are allowed!");
        }

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in first!"
            );
        }

        User user = userService.getUserById(userId);

        return documentService.uploadAndSave(file, user);
    }

    // Get only logged-in user's documents
    @GetMapping
    public List<Map<String, Object>> getAllDocuments(
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        return documentService.getAllDocuments(userId)
                .stream()
                .map(document -> Map.<String, Object>of(
                        "id", document.getId(),
                        "fileName", document.getFileName(),
                        "uploadedAt", document.getUploadedAt(),
                        "fileSize", document.getFileData() != null
                                ? document.getFileData().length
                                : 0
                ))
                .toList();
    }

    // Get document details only if it belongs to logged-in user
    @GetMapping("/{id}")
    public Map<String, Object> getDocumentById(
            @PathVariable Long id,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        Document document = documentService.getDocumentById(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Document not found!"
                ));

        return Map.of(
                "id", document.getId(),
                "fileName", document.getFileName(),
                "uploadedAt", document.getUploadedAt(),
                "extractedText", document.getExtractedText()
        );
    }

    // Download only logged-in user's PDF
    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadDocument(
            @PathVariable Long id,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        Document document = documentService.getDocumentById(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Document not found!"
                ));

        byte[] fileData = document.getFileData();

        if (fileData == null || fileData.length == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Original PDF is not available. Please upload this PDF again."
            );
        }

        ContentDisposition contentDisposition =
                ContentDisposition.attachment()
                        .filename(document.getFileName(), StandardCharsets.UTF_8)
                        .build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        contentDisposition.toString()
                )
                .body(fileData);
    }

    // Get chunks only if document belongs to logged-in user
    @GetMapping("/{id}/chunks")
    public List<DocumentChunk> getDocumentChunks(
            @PathVariable Long id,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        documentService.getDocumentById(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Document not found!"
                ));

        return textChunkService.getChunksByDocumentId(id);
    }

    // Delete only logged-in user's document
    @DeleteMapping("/{id}")
    public String deleteDocument(
            @PathVariable Long id,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        documentService.getDocumentById(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Document not found!"
                ));

        documentService.deleteDocument(id);

        return "Document deleted successfully with ID: " + id;
    }
}
