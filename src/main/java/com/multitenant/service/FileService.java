package com.multitenant.service;

import com.multitenant.dto.FileDTO;
import com.multitenant.entity.FileMetadata;
import com.multitenant.exception.FileEmptyException;
import com.multitenant.exception.FileNotFoundException;
import com.multitenant.exception.FileSizeExceededException;
import com.multitenant.exception.ForbiddenAccessException;
import com.multitenant.repository.FileRepository;
import com.multitenant.security.CustomUserDetails;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class FileService {

    private final FileRepository fileRepository;
    private static final long MAX_FILE_SIZE = 104857600; // 100MB

    @Transactional
    public FileDTO uploadFile(String fileName, Long fileSize, 
                             String contentType, byte[] fileContent) {
        // Validate file
        if (fileContent == null || fileContent.length == 0) {
            throw new FileEmptyException("File content cannot be empty");
        }

        if (fileSize > MAX_FILE_SIZE) {
            throw new FileSizeExceededException(
                    "File size exceeds maximum allowed size of 100MB");
        }

        // Get current user
        CustomUserDetails currentUser = (CustomUserDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        // Create file metadata
        FileMetadata fileMetadata = FileMetadata.builder()
                .userId(currentUser.getId())
                .fileName(fileName)
                .fileSize(fileSize)
                .contentType(contentType)
                .fileContent(fileContent)
                .build();

        FileMetadata savedFile = fileRepository.save(fileMetadata);
        log.info("File uploaded successfully: {} by user: {}", fileName, currentUser.getId());

        return mapToDTO(savedFile);
    }

    @Transactional(readOnly = true)
    public FileDTO getFileById(Long id) {
        // Get current user
        CustomUserDetails currentUser = (CustomUserDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        FileMetadata file = fileRepository.findById(id)
                .orElseThrow(() -> new FileNotFoundException("File not found with id: " + id));

        // Check authorization: only PLATFORM_ADMIN, file owner, or TENANT_ADMIN in same tenant
        if (!"PLATFORM_ADMIN".equals(currentUser.getRole()) && 
            !currentUser.getId().equals(file.getUserId())) {
            throw new ForbiddenAccessException("You don't have permission to view this file");
        }

        return mapToDTO(file);
    }

    @Transactional(readOnly = true)
    public List<FileDTO> getUserFiles(Long userId) {
        // Get current user
        CustomUserDetails currentUser = (CustomUserDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        // Check authorization: only the user themselves or PLATFORM_ADMIN
        if (!"PLATFORM_ADMIN".equals(currentUser.getRole()) && 
            !currentUser.getId().equals(userId)) {
            throw new ForbiddenAccessException("You don't have permission to view these files");
        }

        return fileRepository.findByUserId(userId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FileDTO> getAllFiles() {
        // Get current user
        CustomUserDetails currentUser = (CustomUserDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        // Check authorization: only PLATFORM_ADMIN
        if (!"PLATFORM_ADMIN".equals(currentUser.getRole())) {
            throw new ForbiddenAccessException("Only platform admins can view all files");
        }

        return fileRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteFile(Long id) {
        FileMetadata file = fileRepository.findById(id)
                .orElseThrow(() -> new FileNotFoundException("File not found with id: " + id));

        fileRepository.delete(file);
        log.info("File deleted successfully: {}", file.getFileName());
    }

    private FileDTO mapToDTO(FileMetadata fileMetadata) {
        return FileDTO.builder()
                .id(fileMetadata.getId())
                .userId(fileMetadata.getUserId())
                .fileName(fileMetadata.getFileName())
                .fileSize(fileMetadata.getFileSize())
                .contentType(fileMetadata.getContentType())
                .uploadedAt(fileMetadata.getUploadedAt())
                .build();
    }
}
