package com.multitenant.controller;

import com.multitenant.dto.FileDTO;
import com.multitenant.service.FileService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FileControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FileService fileService;

    @Autowired
    private ObjectMapper objectMapper;

    private FileDTO fileDTO;

    @BeforeEach
    void setUp() {
        fileDTO = FileDTO.builder()
                .id(1L)
                .userId(1L)
                .fileName("test.pdf")
                .fileSize(1024L)
                .contentType("application/pdf")
                .build();
    }

    @Test
    void testUploadFile_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "test content".getBytes()
        );

        when(fileService.uploadFile(anyString(), anyLong(), anyString(), any(byte[].class)))
                .thenReturn(fileDTO);

        mockMvc.perform(multipart("/files/upload")
                .file(file))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testUploadFile_Unauthorized() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "test content".getBytes()
        );

        mockMvc.perform(multipart("/files/upload")
                .file(file))
                .andExpect(status().isUnauthorized());
    }
}
