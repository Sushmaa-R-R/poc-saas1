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
public class TenantDTO {

    private Long id;

    @NotBlank(message = "Tenant identifier is required")
    private String tenantIdentifier;

    @NotBlank(message = "Tenant name is required")
    private String name;

    @NotBlank(message = "Admin email is required")
    @Email(message = "Admin email should be valid")
    private String adminEmail;

    @NotBlank(message = "Admin first name is required")
    private String adminFirstName;

    @NotBlank(message = "Admin last name is required")
    private String adminLastName;

    @NotBlank(message = "Admin password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String adminPassword;

    private String databaseSchema;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class CreateTenantRequest {

    @NotBlank(message = "Tenant identifier is required")
    private String tenantIdentifier;

    @NotBlank(message = "Tenant name is required")
    private String name;

    @NotBlank(message = "Admin email is required")
    @Email(message = "Admin email should be valid")
    private String adminEmail;

    @NotBlank(message = "Admin first name is required")
    private String adminFirstName;

    @NotBlank(message = "Admin last name is required")
    private String adminLastName;

    @NotBlank(message = "Admin password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String adminPassword;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class TenantResponseDTO {

    private Long id;

    private String tenantIdentifier;

    private String name;

    private String adminEmail;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
