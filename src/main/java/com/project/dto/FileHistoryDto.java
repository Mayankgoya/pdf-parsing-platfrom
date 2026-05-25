package com.project.dto;

import java.time.LocalDateTime;

public class FileHistoryDto {

    private Long id;
    private String originalFileName;
    private String generatedExcelName;
    private String uploadStatus;
    private LocalDateTime createdAt;

    public FileHistoryDto() {
    }

    public FileHistoryDto(Long id, String originalFileName, String generatedExcelName, String uploadStatus, LocalDateTime createdAt) {
        this.id = id;
        this.originalFileName = originalFileName;
        this.generatedExcelName = generatedExcelName;
        this.uploadStatus = uploadStatus;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getUploadStatus() {
        return uploadStatus;
    }

    public void setUploadStatus(String uploadStatus) {
        this.uploadStatus = uploadStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
