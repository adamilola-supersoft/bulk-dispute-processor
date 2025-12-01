package com.supersoft.sparkpay.bulk_dispute_processor.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class ProofServiceImpl implements ProofService {

    @Value("${bulk.files.base-path:C:/Users/USER/Downloads/sparkpay.bulk_dispute_processor/sparkpay.bulk_dispute_processor}")
    private String basePath;

    @Value("${bulk.proofs.relative-path:/proofs}")
    private String relativePath;

    @Value("${bulk.proofs.max-size-mb:10}")
    private int maxSizeMb;

    @Value("${bulk.proofs.allowed-extensions:pdf,jpg,jpeg,png,doc,docx}")
    private String allowedExtensions;

    @Value("${bulk.proofs.replace-existing:true}")
    private boolean replaceExisting;

    @Override
    public String uploadProof(String uniqueCode, MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Proof file is empty");
        }

        // Validate file size
        if (file.getSize() > (long) maxSizeMb * 1024 * 1024) {
            throw new IllegalArgumentException("Proof file too large. Maximum size: " + maxSizeMb + "MB");
        }

        // Validate file extension
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new IllegalArgumentException("Proof file must have a valid filename");
        }

        String fileExtension = getFileExtension(originalFilename);
        List<String> allowedExts = Arrays.asList(allowedExtensions.split(","));
        if (!allowedExts.contains(fileExtension.toLowerCase())) {
            throw new IllegalArgumentException("Invalid file type. Allowed extensions: " + allowedExtensions);
        }

        // Construct full path for saving: base-path + relative-path
        Path fullBaseDir = Paths.get(basePath, relativePath);
        Files.createDirectories(fullBaseDir);

        // Check if proof already exists and handle based on configuration
        String existingRelativePath = getProofFilePath(uniqueCode);
        if (existingRelativePath != null) {
            if (replaceExisting) {
                try {
                    Path existingFullPath = getFullPath(existingRelativePath);
                    Files.deleteIfExists(existingFullPath);
                    log.info("Deleted existing proof file: {}", existingFullPath);
                } catch (IOException e) {
                    log.warn("Failed to delete existing proof file: {}", existingRelativePath, e);
                }
            } else {
                throw new IllegalArgumentException("Proof already exists for unique code: " + uniqueCode + ". Set bulk.proofs.replace-existing=true to allow replacement.");
            }
        }

        // Generate filename using unique code and timestamp
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = uniqueCode + "_" + timestamp + "." + fileExtension;
        Path fullFilePath = fullBaseDir.resolve(filename);

        // Save file
        Files.copy(file.getInputStream(), fullFilePath, StandardCopyOption.REPLACE_EXISTING);

        // Return only relative path for database storage
        String relativeFilePath = relativePath + "/" + filename;
        log.info("Proof uploaded successfully: uniqueCode={}, filename={}, size={} bytes (stored as: {})", 
                uniqueCode, filename, file.getSize(), relativeFilePath);

        return relativeFilePath;
    }

    @Override
    public String uploadProofWithoutValidation(String uniqueCode, MultipartFile file) throws IOException {
        // Only check for empty file (basic safety check)
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Proof file is empty");
        }

        // Construct full path for saving: base-path + relative-path
        Path fullBaseDir = Paths.get(basePath, relativePath);
        Files.createDirectories(fullBaseDir);

        // Check if proof already exists and handle based on configuration
        String existingRelativePath = getProofFilePath(uniqueCode);
        if (existingRelativePath != null) {
            if (replaceExisting) {
                try {
                    Path existingFullPath = getFullPath(existingRelativePath);
                    Files.deleteIfExists(existingFullPath);
                    log.info("Deleted existing proof file: {}", existingFullPath);
                } catch (IOException e) {
                    log.warn("Failed to delete existing proof file: {}", existingRelativePath, e);
                }
            } else {
                throw new IllegalArgumentException("Proof already exists for unique code: " + uniqueCode + ". Set bulk.proofs.replace-existing=true to allow replacement.");
            }
        }

        // Generate filename using unique code and timestamp
        String originalFilename = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFilename);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = uniqueCode + "_" + timestamp + "." + fileExtension;
        Path fullFilePath = fullBaseDir.resolve(filename);

        // Save file
        Files.copy(file.getInputStream(), fullFilePath, StandardCopyOption.REPLACE_EXISTING);

        // Return only relative path for database storage
        String relativeFilePath = relativePath + "/" + filename;
        log.info("Proof uploaded successfully: uniqueCode={}, filename={}, size={} bytes (stored as: {})", 
                uniqueCode, filename, file.getSize(), relativeFilePath);

        return relativeFilePath;
    }

    @Override
    public String uploadProofWithoutValidation(String uniqueCode, MultipartFile file, boolean replaceExisting) throws IOException {
        // Only check for empty file (basic safety check)
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Proof file is empty");
        }

        // Construct full path for saving: base-path + relative-path
        Path fullBaseDir = Paths.get(basePath, relativePath);
        Files.createDirectories(fullBaseDir);

        // Check if proof already exists and handle based on parameter
        String existingRelativePath = getProofFilePath(uniqueCode);
        if (existingRelativePath != null) {
            if (replaceExisting) {
                try {
                    Path existingFullPath = getFullPath(existingRelativePath);
                    Files.deleteIfExists(existingFullPath);
                    log.info("Deleted existing proof file: {}", existingFullPath);
                } catch (IOException e) {
                    log.warn("Failed to delete existing proof file: {}", existingRelativePath, e);
                }
            } else {
                throw new IllegalArgumentException("Proof already exists for unique code: " + uniqueCode + ". Set replaceExisting=true to allow replacement.");
            }
        }

        // Generate filename using unique code and timestamp
        String originalFilename = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFilename);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = uniqueCode + "_" + timestamp + "." + fileExtension;
        Path fullFilePath = fullBaseDir.resolve(filename);

        // Save file
        Files.copy(file.getInputStream(), fullFilePath, StandardCopyOption.REPLACE_EXISTING);

        // Return only relative path for database storage
        String relativeFilePath = relativePath + "/" + filename;
        log.info("Proof uploaded successfully: uniqueCode={}, filename={}, size={} bytes (stored as: {})", 
                uniqueCode, filename, file.getSize(), relativeFilePath);

        return relativeFilePath;
    }

    @Override
    public String getProofFilePath(String uniqueCode) {
        // Construct full path for searching: base-path + relative-path
        Path fullBaseDir = Paths.get(basePath, relativePath);
        if (!Files.exists(fullBaseDir)) {
            return null;
        }

        try {
            return Files.list(fullBaseDir)
                    .filter(path -> path.getFileName().toString().startsWith(uniqueCode + "_"))
                    .findFirst()
                    .map(path -> {
                        // Convert full path to relative path
                        String fullPath = path.toString();
                        String relativePathStr = relativePath + "/" + path.getFileName().toString();
                        return relativePathStr;
                    })
                    .orElse(null);
        } catch (IOException e) {
            log.error("Error finding proof file for uniqueCode: {}", uniqueCode, e);
            return null;
        }
    }

    /**
     * Convert a relative path (from database) to full path for file operations
     * @param relativeFilePath Relative path like /proofs/123_20251022_135958.png
     * @return Full path for file operations
     */
    private Path getFullPath(String relativeFilePath) {
        if (relativeFilePath == null || relativeFilePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Relative file path cannot be null or empty");
        }
        // Ensure relative path starts with /
        String normalizedRelative = relativeFilePath.startsWith("/") 
            ? relativeFilePath 
            : "/" + relativeFilePath;
        return Paths.get(basePath, normalizedRelative);
    }

    @Override
    public boolean proofExists(String uniqueCode) {
        return getProofFilePath(uniqueCode) != null;
    }

    @Override
    public boolean deleteProof(String uniqueCode) {
        String relativeFilePath = getProofFilePath(uniqueCode);
        if (relativeFilePath == null) {
            return false;
        }

        try {
            Path fullPath = getFullPath(relativeFilePath);
            Files.deleteIfExists(fullPath);
            log.info("Proof deleted successfully: uniqueCode={}, path={}", uniqueCode, fullPath);
            return true;
        } catch (IOException e) {
            log.error("Error deleting proof file for uniqueCode: {}", uniqueCode, e);
            return false;
        }
    }

    @Override
    public byte[] downloadProof(String uniqueCode) throws IOException {
        String relativeFilePath = getProofFilePath(uniqueCode);
        if (relativeFilePath == null) {
            throw new IOException("Proof file not found for uniqueCode: " + uniqueCode);
        }

        Path fullPath = getFullPath(relativeFilePath);
        return Files.readAllBytes(fullPath);
    }

    /**
     * Get full path for a proof file using its relative path from database
     * @param relativeFilePath Relative path like /proofs/123_20251022_135958.png
     * @return Full path for file operations
     */
    public Path getProofFullPath(String relativeFilePath) {
        return getFullPath(relativeFilePath);
    }

    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
            throw new IllegalArgumentException("Invalid filename: " + filename);
        }
        return filename.substring(lastDotIndex + 1);
    }
}
