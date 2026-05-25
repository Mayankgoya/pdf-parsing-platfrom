package com.project.dto;

public class FileUploadResponse {

    private String originalFileName;
    private String generatedExcelName;
    private String uploadStatus;
    private String message;

    public FileUploadResponse() {
    }

    public FileUploadResponse(String originalFileName, String generatedExcelName, String uploadStatus, String message) {
        this.originalFileName = originalFileName;
        this.generatedExcelName = generatedExcelName;
        this.uploadStatus = uploadStatus;
        this.message = message;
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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
