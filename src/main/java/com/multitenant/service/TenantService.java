package com.multitenant.service;

import com.multitenant.dto.TenantDTO;
import com.multitenant.entity.Tenant;
import com.multitenant.entity.User;
import com.multitenant.entity.UserRole;
import com.multitenant.exception.TenantAlreadyExistsException;
import com.multitenant.exception.TenantNotFoundException;
import com.multitenant.repository.TenantRepository;
import com.multitenant.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SchemaService schemaService;

    @Transactional
    public TenantDTO createTenant(TenantDTO tenantDTO) {
        // Check if tenant already exists
        if (tenantRepository.existsByTenantIdentifier(tenantDTO.getTenantIdentifier())) {
            throw new TenantAlreadyExistsException(
                    "Tenant with identifier '" + tenantDTO.getTenantIdentifier() + "' already exists");
        }

        if (tenantRepository.existsByAdminEmail(tenantDTO.getAdminEmail())) {
            throw new TenantAlreadyExistsException(
                    "Tenant with admin email '" + tenantDTO.getAdminEmail() + "' already exists");
        }

        // Generate database schema name
        String schemaName = "tenant_" + tenantDTO.getTenantIdentifier().toLowerCase().replace("-", "_");

        // Create schema in database
        schemaService.createSchema(schemaName);

        // Create tenant entity
        Tenant tenant = Tenant.builder()
                .tenantIdentifier(tenantDTO.getTenantIdentifier())
                .name(tenantDTO.getName())
                .databaseSchema(schemaName)
                .adminEmail(tenantDTO.getAdminEmail())
                .adminFirstName(tenantDTO.getAdminFirstName())
                .adminLastName(tenantDTO.getAdminLastName())
                .adminPassword(passwordEncoder.encode(tenantDTO.getAdminPassword()))
                .build();

        Tenant savedTenant = tenantRepository.save(tenant);

        // Create tenant admin user
        User tenantAdmin = User.builder()
                .email(tenantDTO.getAdminEmail())
                .firstName(tenantDTO.getAdminFirstName())
                .lastName(tenantDTO.getAdminLastName())
                .password(passwordEncoder.encode(tenantDTO.getAdminPassword()))
                .role(UserRole.TENANT_ADMIN)
                .tenantId(savedTenant.getId())
                .build();

        userRepository.save(tenantAdmin);

        log.info("Tenant created successfully: {}", savedTenant.getTenantIdentifier());

        return mapToDTO(savedTenant);
    }

    @Transactional(readOnly = true)
    public TenantDTO getTenantById(Long id) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new TenantNotFoundException("Tenant not found with id: " + id));
        return mapToDTO(tenant);
    }

    @Transactional(readOnly = true)
    public TenantDTO getTenantByIdentifier(String tenantIdentifier) {
        Tenant tenant = tenantRepository.findByTenantIdentifier(tenantIdentifier)
                .orElseThrow(() -> new TenantNotFoundException(
                        "Tenant not found with identifier: " + tenantIdentifier));
        return mapToDTO(tenant);
    }

    @Transactional(readOnly = true)
    public List<TenantDTO> getAllTenants() {
        return tenantRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public void deleteTenant(Long id) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new TenantNotFoundException("Tenant not found with id: " + id));

        // Delete schema from database
        schemaService.dropSchema(tenant.getDatabaseSchema());

        tenantRepository.delete(tenant);
        log.info("Tenant deleted successfully: {}", tenant.getTenantIdentifier());
    }

    private TenantDTO mapToDTO(Tenant tenant) {
        return TenantDTO.builder()
                .id(tenant.getId())
                .tenantIdentifier(tenant.getTenantIdentifier())
                .name(tenant.getName())
                .adminEmail(tenant.getAdminEmail())
                .adminFirstName(tenant.getAdminFirstName())
                .adminLastName(tenant.getAdminLastName())
                .databaseSchema(tenant.getDatabaseSchema())
                .status(tenant.getStatus().toString())
                .createdAt(tenant.getCreatedAt())
                .updatedAt(tenant.getUpdatedAt())
                .build();
    }
}
