package com.project.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "uploaded_files")
public class UploadedFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "original_file_name", nullable = false)
    private String originalFileName;

    @Column(name = "generated_excel_name")
    private String generatedExcelName;

    @Column(name = "pdf_path")
    private String pdfPath;

    @Column(name = "upload_status", nullable = false)
    private String uploadStatus;

    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "DATETIME")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "file", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProcessingHistory> processingHistory = new ArrayList<>();

    public UploadedFile() {
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getGeneratedExcelName() {
        return generatedExcelName;
    }

    public void setGeneratedExcelName(String generatedExcelName) {
        this.generatedExcelName = generatedExcelName;
    }

    public String getPdfPath() {
        return pdfPath;
    }

    public void setPdfPath(String pdfPath) {
        this.pdfPath = pdfPath;
    }

    public String getUploadStatus() {
        return uploadStatus;
    }

    public void setUploadStatus(String uploadStatus) {
        this.uploadStatus = uploadStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<ProcessingHistory> getProcessingHistory() {
        return processingHistory;
    }

    public void setProcessingHistory(List<ProcessingHistory> processingHistory) {
        this.processingHistory = processingHistory;
    }

    public void addProcessingHistory(ProcessingHistory history) {
        processingHistory.add(history);
        history.setFile(this);
    }

    public void removeProcessingHistory(ProcessingHistory history) {
        processingHistory.remove(history);
        history.setFile(null);
    }
}
