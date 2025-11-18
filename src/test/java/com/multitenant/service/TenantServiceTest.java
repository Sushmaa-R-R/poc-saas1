package com.multitenant.service;

import com.multitenant.dto.TenantDTO;
import com.multitenant.entity.Tenant;
import com.multitenant.exception.TenantAlreadyExistsException;
import com.multitenant.exception.TenantNotFoundException;
import com.multitenant.repository.TenantRepository;
import com.multitenant.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TenantServiceTest {

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private SchemaService schemaService;

    @InjectMocks
    private TenantService tenantService;

    private TenantDTO tenantDTO;
    private Tenant tenant;

    @BeforeEach
    void setUp() {
        tenantDTO = TenantDTO.builder()
                .tenantIdentifier("test-tenant")
                .name("Test Tenant")
                .adminEmail("admin@test.com")
                .adminFirstName("Admin")
                .adminLastName("User")
                .adminPassword("password123")
                .build();

        tenant = Tenant.builder()
                .id(1L)
                .tenantIdentifier("test-tenant")
                .name("Test Tenant")
                .databaseSchema("tenant_test_tenant")
                .adminEmail("admin@test.com")
                .adminFirstName("Admin")
                .adminLastName("User")
                .build();
    }

    @Test
    void testCreateTenant_Success() {
        when(tenantRepository.existsByTenantIdentifier(anyString())).thenReturn(false);
        when(tenantRepository.existsByAdminEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(tenantRepository.save(any(Tenant.class))).thenReturn(tenant);

        TenantDTO result = tenantService.createTenant(tenantDTO);

        assertNotNull(result);
        assertEquals("test-tenant", result.getTenantIdentifier());
        verify(tenantRepository, times(1)).save(any(Tenant.class));
        verify(userRepository, times(1)).save(any());
    }

    @Test
    void testCreateTenant_TenantAlreadyExists() {
        when(tenantRepository.existsByTenantIdentifier(anyString())).thenReturn(true);

        assertThrows(TenantAlreadyExistsException.class, () ->
                tenantService.createTenant(tenantDTO));
    }

    @Test
    void testGetTenantById_Success() {
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(tenant));

        TenantDTO result = tenantService.getTenantById(1L);

        assertNotNull(result);
        assertEquals("test-tenant", result.getTenantIdentifier());
    }

    @Test
    void testGetTenantById_NotFound() {
        when(tenantRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(TenantNotFoundException.class, () ->
                tenantService.getTenantById(1L));
    }

    @Test
    void testGetTenantByIdentifier_Success() {
        when(tenantRepository.findByTenantIdentifier("test-tenant"))
                .thenReturn(Optional.of(tenant));

        TenantDTO result = tenantService.getTenantByIdentifier("test-tenant");

        assertNotNull(result);
        assertEquals("test-tenant", result.getTenantIdentifier());
    }

    @Test
    void testGetTenantByIdentifier_NotFound() {
        when(tenantRepository.findByTenantIdentifier("non-existent"))
                .thenReturn(Optional.empty());

        assertThrows(TenantNotFoundException.class, () ->
                tenantService.getTenantByIdentifier("non-existent"));
    }
}
