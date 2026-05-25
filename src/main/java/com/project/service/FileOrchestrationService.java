package com.project.service;

import com.project.dto.ExtractedDataDto;
import com.project.dto.FileHistoryDto;
import com.project.dto.FileUploadResponse;
import com.project.exception.FileProcessingException;
import com.project.exception.UserNotFoundException;
import com.project.model.ProcessingHistory;
import com.project.model.UploadedFile;
import com.project.model.User;
import com.project.repository.ProcessingHistoryRepository;
import com.project.repository.UploadedFileRepository;
import com.project.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FileOrchestrationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UploadedFileRepository uploadedFileRepository;

    @Autowired
    private ProcessingHistoryRepository processingHistoryRepository;

    @Autowired
    private PdfProcessingService pdfProcessingService;

    @Autowired
    private ExcelService excelService;

    public FileUploadResponse processFile(MultipartFile file, Long userId) {
        String originalFilename = StringUtils.hasText(file.getOriginalFilename()) ? file.getOriginalFilename() : "uploaded.pdf";
        
        // Security: Prevent Directory Traversal by extracting just the file name
        originalFilename = Paths.get(originalFilename).getFileName().toString();
        
        // Security: Validate file type
        if (!"application/pdf".equalsIgnoreCase(file.getContentType()) && !originalFilename.toLowerCase().endsWith(".pdf")) {
            throw new FileProcessingException("Invalid file format. Only PDF files are allowed.");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found for id: " + userId));

        UploadedFile uploadedFile = new UploadedFile();
        uploadedFile.setUser(user);
        uploadedFile.setOriginalFileName(originalFilename);
        uploadedFile.setUploadStatus("UPLOADED");
        uploadedFile = uploadedFileRepository.save(uploadedFile);

        try {
            Path pdfDirectory = Paths.get("file-storage", "pdf").toAbsolutePath();
            Files.createDirectories(pdfDirectory);
            Path pdfPath = pdfDirectory.resolve(System.currentTimeMillis() + "-" + originalFilename);
            Files.copy(file.getInputStream(), pdfPath, StandardCopyOption.REPLACE_EXISTING);
            uploadedFile.setPdfPath(pdfPath.toString());

            List<ExtractedDataDto> extractedData = pdfProcessingService.extractData(file);
            byte[] excelBytes = excelService.generateExcel(extractedData);

            String excelFileName = createExcelFileName(extractedData, originalFilename);
            Path excelDirectory = Paths.get("file-storage", "excel").toAbsolutePath();
            Files.createDirectories(excelDirectory);
            Path excelPath = excelDirectory.resolve(excelFileName);
            Files.write(excelPath, excelBytes);

            uploadedFile.setGeneratedExcelName(excelFileName);
            uploadedFile.setUploadStatus("PROCESSED");
            uploadedFile = uploadedFileRepository.save(uploadedFile);

            ProcessingHistory history = new ProcessingHistory();
            history.setFile(uploadedFile);
            history.setRecordsExtracted(extractedData.size());
            history.setProcessingStatus("SUCCESS");
            history.setErrorMessage(null);
            processingHistoryRepository.save(history);

            return new FileUploadResponse(originalFilename, excelFileName, "PROCESSED", "File processed successfully");
        } catch (IOException exception) {
            uploadedFile.setUploadStatus("FAILED");
            uploadedFileRepository.save(uploadedFile);

            ProcessingHistory history = new ProcessingHistory();
            history.setFile(uploadedFile);
            history.setRecordsExtracted(0);
            history.setProcessingStatus("FAILED");
            history.setErrorMessage(exception.getMessage());
            processingHistoryRepository.save(history);
            throw new FileProcessingException("Failed to process file: " + exception.getMessage(), exception);
        }
    }

    public List<FileHistoryDto> getFileHistoryForUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("User not found for id: " + userId);
        }
        return uploadedFileRepository.findByUserId(userId).stream()
                .map(file -> new FileHistoryDto(
                        file.getId(),
                        file.getOriginalFileName(),
                        file.getGeneratedExcelName(),
                        file.getUploadStatus(),
                        file.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }

    public Path getExcelFilePath(Long fileId, Long userId) {
        UploadedFile uploadedFile = uploadedFileRepository.findById(fileId)
                .orElseThrow(() -> new FileProcessingException("Uploaded file not found with id: " + fileId));

        if (!uploadedFile.getUser().getId().equals(userId)) {
            throw new FileProcessingException("Unauthorized access to file id: " + fileId);
        }

        if (!StringUtils.hasText(uploadedFile.getGeneratedExcelName())) {
            throw new FileProcessingException("No generated Excel available for file id: " + fileId);
        }

        Path excelPath = Paths.get("file-storage", "excel", uploadedFile.getGeneratedExcelName()).toAbsolutePath();
        if (!Files.exists(excelPath) || !Files.isReadable(excelPath)) {
            throw new FileProcessingException("Generated Excel file not found for file id: " + fileId);
        }
        return excelPath;
    }

    public void deleteFile(Long fileId, Long userId) {
        UploadedFile uploadedFile = uploadedFileRepository.findById(fileId)
                .orElseThrow(() -> new FileProcessingException("Uploaded file not found with id: " + fileId));

        if (!uploadedFile.getUser().getId().equals(userId)) {
            throw new FileProcessingException("Unauthorized access to file id: " + fileId);
        }

        deletePhysicalFile(uploadedFile.getPdfPath());
        deletePhysicalFile(Paths.get("file-storage", "excel", uploadedFile.getGeneratedExcelName()).toAbsolutePath().toString());
        uploadedFileRepository.delete(uploadedFile);
    }

    private void deletePhysicalFile(String pathString) {
        if (StringUtils.hasText(pathString)) {
            try {
                Path path = Paths.get(pathString).toAbsolutePath();
                if (Files.exists(path)) {
                    Files.delete(path);
                }
            } catch (IOException ignored) {
                // deletion errors are ignored to avoid failure during cleanup
            }
        }
    }

    private String createExcelFileName(List<ExtractedDataDto> extractedData, String originalFilename) {
        String invoiceNumber = extractedData.stream()
                .findFirst()
                .map(ExtractedDataDto::getInvoiceNumber)
                .filter(StringUtils::hasText)
                .orElse(null);

        String baseName = StringUtils.hasText(invoiceNumber) ? invoiceNumber : originalFilename.replaceAll("\\.[^.]+$", "");
        String safeBaseName = baseName.replaceAll("[^a-zA-Z0-9-_ ]", "_");
        return safeBaseName + "-" + System.currentTimeMillis() + ".xlsx";
    }
}
