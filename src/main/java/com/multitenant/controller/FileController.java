package com.multitenant.controller;

import com.multitenant.dto.FileDTO;
import com.multitenant.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/files")
@AllArgsConstructor
@Tag(name = "Files", description = "File management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Upload a file", description = "Upload a file to the system")
    public ResponseEntity<FileDTO> uploadFile(
            @RequestParam("file") MultipartFile file) throws IOException {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        FileDTO uploadedFile = fileService.uploadFile(
                file.getOriginalFilename(),
                file.getSize(),
                file.getContentType(),
                file.getBytes()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(uploadedFile);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get file by ID", description = "Retrieve file metadata by ID")
    public ResponseEntity<FileDTO> getFileById(@PathVariable Long id) {
        FileDTO file = fileService.getFileById(id);
        return ResponseEntity.ok(file);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user files", description = "Retrieve all files uploaded by a specific user")
    public ResponseEntity<List<FileDTO>> getUserFiles(@PathVariable Long userId) {
        List<FileDTO> files = fileService.getUserFiles(userId);
        return ResponseEntity.ok(files);
    }

    @GetMapping
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "List all files", description = "Get a list of all files (platform admin only)")
    public ResponseEntity<List<FileDTO>> getAllFiles() {
        List<FileDTO> files = fileService.getAllFiles();
        return ResponseEntity.ok(files);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete a file", description = "Delete a file from the system")
    public ResponseEntity<Void> deleteFile(@PathVariable Long id) {
        fileService.deleteFile(id);
        return ResponseEntity.noContent().build();
    }
}
