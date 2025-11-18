package com.multitenant.controller;

import com.multitenant.dto.TenantDTO;
import com.multitenant.service.TenantService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TenantControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TenantService tenantService;

    @Autowired
    private ObjectMapper objectMapper;

    private TenantDTO tenantDTO;

    @BeforeEach
    void setUp() {
        tenantDTO = TenantDTO.builder()
                .id(1L)
                .tenantIdentifier("test-tenant")
                .name("Test Tenant")
                .adminEmail("admin@test.com")
                .adminFirstName("Admin")
                .adminLastName("User")
                .adminPassword("password123")
                .databaseSchema("tenant_test_tenant")
                .status("ACTIVE")
                .build();
    }

    @Test
    void testCreateTenant_Success() throws Exception {
        when(tenantService.createTenant(any(TenantDTO.class))).thenReturn(tenantDTO);

        mockMvc.perform(post("/tenants")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tenantDTO)))
                .andExpect(status().isCreated());
    }

    @Test
    void testCreateTenant_Unauthorized() throws Exception {
        mockMvc.perform(post("/tenants")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tenantDTO)))
                .andExpect(status().isUnauthorized());
    }
}
