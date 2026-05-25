package com.project.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "processing_history")
public class ProcessingHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id", nullable = false)
    private UploadedFile file;

    @Column(name = "processing_time", nullable = false, columnDefinition = "DATETIME")
    private LocalDateTime processingTime;

    @Column(name = "records_extracted", nullable = false)
    private Integer recordsExtracted;

    @Column(name = "processing_status", nullable = false)
    private String processingStatus;

    @Column(name = "error_message")
    private String errorMessage;

    public ProcessingHistory() {
    }

    @PrePersist
    protected void onCreate() {
        this.processingTime = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UploadedFile getFile() {
        return file;
    }

    public void setFile(UploadedFile file) {
        this.file = file;
    }

    public LocalDateTime getProcessingTime() {
        return processingTime;
    }

    public void setProcessingTime(LocalDateTime processingTime) {
        this.processingTime = processingTime;
    }

    public Integer getRecordsExtracted() {
        return recordsExtracted;
    }

    public void setRecordsExtracted(Integer recordsExtracted) {
        this.recordsExtracted = recordsExtracted;
    }

    public String getProcessingStatus() {
        return processingStatus;
    }

    public void setProcessingStatus(String processingStatus) {
        this.processingStatus = processingStatus;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
