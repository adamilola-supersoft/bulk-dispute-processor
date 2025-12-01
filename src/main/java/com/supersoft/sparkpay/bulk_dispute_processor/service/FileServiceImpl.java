package com.supersoft.sparkpay.bulk_dispute_processor.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class FileServiceImpl implements FileService {

    @Value("${bulk.files.base-path:C:/Users/USER/Downloads/sparkpay.bulk_dispute_processor/sparkpay.bulk_dispute_processor}")
    private String basePath;

    @Value("${bulk.files.relative-path:/uploads}")
    private String relativePath;

    public String saveSessionFile(Long sessionId, MultipartFile file) throws IOException {
        // Construct full path for saving: base-path + relative-path
        Path fullBaseDir = Paths.get(basePath, relativePath);
        Files.createDirectories(fullBaseDir);
        
        String fileName = sessionId + ".csv";
        Path fullFilePath = fullBaseDir.resolve(fileName);
        
        // Write to temp file first, then atomically move to final location
        Path tempPath = fullBaseDir.resolve(fileName + ".tmp");
        
        try {
            Files.copy(file.getInputStream(), tempPath, StandardCopyOption.REPLACE_EXISTING);
            Files.move(tempPath, fullFilePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(tempPath);
            } catch (IOException cleanupException) {
                log.warn("Failed to clean up temp file: {}", tempPath, cleanupException);
            }
            throw e;
        }
        
        // Return only relative path for database storage
        String relativeFilePath = relativePath + "/" + fileName;
        log.info("Saved session file: {} (stored as: {})", fullFilePath, relativeFilePath);
        return relativeFilePath;
    }

    public String overwriteSessionFile(Long sessionId, MultipartFile file) throws IOException {
        // Construct full path for saving: base-path + relative-path
        Path fullBaseDir = Paths.get(basePath, relativePath);
        String fileName = sessionId + ".csv";
        Path fullFilePath = fullBaseDir.resolve(fileName);
        
        // Backup the existing file before overwriting
        if (Files.exists(fullFilePath)) {
            String backupFileName = sessionId + "_backup_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";
            Path backupPath = fullBaseDir.resolve(backupFileName);
            Files.copy(fullFilePath, backupPath, StandardCopyOption.REPLACE_EXISTING);
            log.info("Created backup: {}", backupPath);
        }
        Path tempPath = fullBaseDir.resolve(fileName + ".tmp");
        
        try {
            Files.copy(file.getInputStream(), tempPath, StandardCopyOption.REPLACE_EXISTING);
            Files.move(tempPath, fullFilePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(tempPath);
            } catch (IOException cleanupException) {
                log.warn("Failed to clean up temp file: {}", tempPath, cleanupException);
            }
            throw e;
        }
        
        // Return only relative path for database storage
        String relativeFilePath = relativePath + "/" + fileName;
        log.info("Overwritten session file: {} (stored as: {})", fullFilePath, relativeFilePath);
        return relativeFilePath;
    }

    public Path getSessionFilePath(Long sessionId) {
        // This method is used when we have sessionId but need to construct path
        // It assumes the relative path pattern: /uploads/{sessionId}.csv
        String relativeFilePath = relativePath + "/" + sessionId + ".csv";
        return getFullPath(relativeFilePath);
    }

    /**
     * Convert a relative path (from database) to full path for file operations
     * @param relativeFilePath Relative path like /uploads/123.csv
     * @return Full path for file operations
     */
    @Override
    public Path getFullPath(String relativeFilePath) {
        if (relativeFilePath == null || relativeFilePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Relative file path cannot be null or empty");
        }
        // Ensure relative path starts with /
        String normalizedRelative = relativeFilePath.startsWith("/") 
            ? relativeFilePath 
            : "/" + relativeFilePath;
        return Paths.get(basePath, normalizedRelative);
    }

    public boolean sessionFileExists(Long sessionId) {
        Path filePath = getSessionFilePath(sessionId);
        return Files.exists(filePath);
    }

    public void deleteSessionFile(Long sessionId) {
        Path filePath = getSessionFilePath(sessionId);
        try {
            Files.deleteIfExists(filePath);
            log.info("Deleted session file: {}", filePath);
        } catch (IOException e) {
            log.error("Failed to delete session file: {}", filePath, e);
        }
    }

    /**
     * Delete a session file using its relative path from database
     * @param relativeFilePath Relative path like /uploads/123.csv
     */
    public void deleteSessionFileByRelativePath(String relativeFilePath) {
        Path fullPath = getFullPath(relativeFilePath);
        try {
            Files.deleteIfExists(fullPath);
            log.info("Deleted session file: {}", fullPath);
        } catch (IOException e) {
            log.error("Failed to delete session file: {}", fullPath, e);
        }
    }

    public String createErrorReportPath(Long sessionId) {
        // Return only relative path for database storage
        String fileName = sessionId + "_errors_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";
        return relativePath + "/" + fileName;
    }

    /**
     * Get full path for error report file
     * @param relativeErrorReportPath Relative path from database
     * @return Full path for file operations
     */
    @Override
    public Path getErrorReportFullPath(String relativeErrorReportPath) {
        return getFullPath(relativeErrorReportPath);
    }
}
