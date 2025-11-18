package com.multitenant.service;

import com.multitenant.dto.FileDTO;
import com.multitenant.entity.FileMetadata;
import com.multitenant.exception.FileEmptyException;
import com.multitenant.exception.FileNotFoundException;
import com.multitenant.exception.FileSizeExceededException;
import com.multitenant.repository.FileRepository;
import com.multitenant.security.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileServiceTest {

    @Mock
    private FileRepository fileRepository;

    @InjectMocks
    private FileService fileService;

    private FileMetadata fileMetadata;
    private CustomUserDetails customUserDetails;

    @BeforeEach
    void setUp() {
        fileMetadata = FileMetadata.builder()
                .id(1L)
                .userId(1L)
                .fileName("test.pdf")
                .fileSize(1024L)
                .contentType("application/pdf")
                .fileContent(new byte[1024])
                .build();

        customUserDetails = CustomUserDetails.builder()
                .id(1L)
                .email("user@test.com")
                .role("STANDARD_USER")
                .tenantId(1L)
                .tenantIdentifier("test")
                .build();
    }

    @Test
    void testUploadFile_Success() {
        setupSecurityContext(customUserDetails);
        when(fileRepository.save(any(FileMetadata.class))).thenReturn(fileMetadata);

        FileDTO result = fileService.uploadFile("test.pdf", 1024L, "application/pdf", 
                new byte[1024]);

        assertNotNull(result);
        assertEquals("test.pdf", result.getFileName());
        verify(fileRepository, times(1)).save(any(FileMetadata.class));
    }

    @Test
    void testUploadFile_EmptyFile() {
        setupSecurityContext(customUserDetails);

        assertThrows(FileEmptyException.class, () ->
                fileService.uploadFile("test.pdf", 0L, "application/pdf", 
                        new byte[0]));
    }

    @Test
    void testUploadFile_FileSizeExceeded() {
        setupSecurityContext(customUserDetails);
        long sizeExceeded = 104857600 + 1; // 100MB + 1 byte

        assertThrows(FileSizeExceededException.class, () ->
                fileService.uploadFile("large.pdf", sizeExceeded, "application/pdf", 
                        new byte[1024]));
    }

    @Test
    void testGetFileById_Success() {
        setupSecurityContext(customUserDetails);
        when(fileRepository.findById(1L)).thenReturn(Optional.of(fileMetadata));

        FileDTO result = fileService.getFileById(1L);

        assertNotNull(result);
        assertEquals("test.pdf", result.getFileName());
    }

    @Test
    void testGetFileById_NotFound() {
        setupSecurityContext(customUserDetails);
        when(fileRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(FileNotFoundException.class, () ->
                fileService.getFileById(1L));
    }

    private void setupSecurityContext(CustomUserDetails userDetails) {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        SecurityContextHolder.setContext(securityContext);
    }
}
