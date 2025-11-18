package com.multitenant.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileDTO {

    private Long id;

    private Long userId;

    @NotBlank(message = "File name is required")
    private String fileName;

    @NotNull(message = "File size is required")
    private Long fileSize;

    @NotBlank(message = "Content type is required")
    private String contentType;

    private LocalDateTime uploadedAt;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class UploadFileRequest {

    @NotBlank(message = "File name is required")
    private String fileName;

    @NotNull(message = "File size is required")
    @Min(1)
    @Max(104857600) // 100MB
    private Long fileSize;

    @NotBlank(message = "Content type is required")
    private String contentType;

    @NotNull(message = "File content is required")
    private byte[] fileContent;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class FileResponseDTO {

    private Long id;

    private Long userId;

    private String fileName;

    private Long fileSize;

    private String contentType;

    private LocalDateTime uploadedAt;
}
