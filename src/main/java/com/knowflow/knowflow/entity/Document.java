
package com.knowflow.knowflow.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fileName;

    @Column(columnDefinition = "TEXT")
    private String extractedText;

    @Column(name = "file_data", columnDefinition = "BYTEA")
    private byte[] fileData;

    private LocalDateTime uploadedAt;
    @ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id")
private User user;

    public Document() {
    }

    public Document(String fileName, String extractedText) {
        this.fileName = fileName;
        this.extractedText = extractedText;
        this.uploadedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }

    public byte[] getFileData() {
        return fileData;
    }

    public void setFileData(byte[] fileData) {
        this.fileData = fileData;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
    public User getUser() {
    return user;
}

public void setUser(User user) {
    this.user = user;
}
}
