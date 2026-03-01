package com.health.user.controller;

import com.health.user.service.FileUploadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 文件上传控制器API测试
 * 使用@WebMvcTest仅测试Web层，不加载完整应用上下文
 */
@WebMvcTest(controllers = FileUploadController.class,
    excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration.class,
        org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration.class,
        org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class
    })
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false",
    "spring.cloud.openfeign.enabled=false"
})
@DisplayName("文件上传控制器API测试")
class FileUploadControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FileUploadService fileUploadService;

    private Map<String, String> uploadResult;

    @BeforeEach
    void setUp() {
        uploadResult = new HashMap<>();
        uploadResult.put("url", "https://example.com/files/avatar.jpg");
        uploadResult.put("filename", "avatar.jpg");
        uploadResult.put("size", "102400");
    }

    @Test
    @DisplayName("POST /file/upload-avatar - 上传用户头像成功")
    void uploadAvatar_Success() throws Exception {
        // Given
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "avatar.jpg",
            MediaType.IMAGE_JPEG_VALUE,
            "test image content".getBytes()
        );

        when(fileUploadService.uploadAvatar(any())).thenReturn(uploadResult);

        // When & Then
        mockMvc.perform(multipart("/file/upload-avatar")
                        .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("头像上传成功"))
                .andExpect(jsonPath("$.data.url").value("https://example.com/files/avatar.jpg"))
                .andExpect(jsonPath("$.data.filename").value("avatar.jpg"));

        verify(fileUploadService).uploadAvatar(any());
    }

    @Test
    @DisplayName("POST /file/upload - 通用文件上传成功")
    void uploadFile_Success() throws Exception {
        // Given
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "document.pdf",
            MediaType.APPLICATION_PDF_VALUE,
            "test pdf content".getBytes()
        );

        Map<String, String> fileResult = new HashMap<>();
        fileResult.put("url", "https://example.com/files/document.pdf");
        fileResult.put("filename", "document.pdf");
        fileResult.put("size", "204800");

        when(fileUploadService.uploadFile(any())).thenReturn(fileResult);

        // When & Then
        mockMvc.perform(multipart("/file/upload")
                        .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("文件上传成功"))
                .andExpect(jsonPath("$.data.url").value("https://example.com/files/document.pdf"))
                .andExpect(jsonPath("$.data.filename").value("document.pdf"));

        verify(fileUploadService).uploadFile(any());
    }

    @Test
    @DisplayName("POST /file/upload-avatar - 上传PNG格式头像成功")
    void uploadAvatarPNG_Success() throws Exception {
        // Given
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "avatar.png",
            "image/png",
            "test png image content".getBytes()
        );

        when(fileUploadService.uploadAvatar(any())).thenReturn(uploadResult);

        // When & Then
        mockMvc.perform(multipart("/file/upload-avatar")
                        .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("头像上传成功"));

        verify(fileUploadService).uploadAvatar(any());
    }
}
