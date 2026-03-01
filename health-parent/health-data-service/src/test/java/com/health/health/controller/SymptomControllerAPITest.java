package com.health.health.controller;

import com.health.health.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.SymptomDTO;
import com.health.health.dto.SymptomSearchRequest;
import com.health.health.service.SymptomService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 症状控制器API测试
 */
@WebMvcTest(controllers = SymptomController.class,
    excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration.class,
        org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration.class,
        org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class
    })
@ContextConfiguration(classes = TestConfig.class)
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false",
    "spring.cloud.openfeign.enabled=false"
})
@DisplayName("症状控制器测试")
class SymptomControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SymptomService symptomService;

    private SymptomDTO mockSymptom;

    @BeforeEach
    void setUp() {
        mockSymptom = new SymptomDTO();
        mockSymptom.setId(1L);
        mockSymptom.setName("头痛");
        mockSymptom.setCategory("神经系统");
        mockSymptom.setBodyPart("头部");
        mockSymptom.setDescription("头部疼痛的感觉");
    }

    @Test
    @DisplayName("GET /health/symptoms - 获取所有症状成功")
    void testGetAllSymptoms_Success() throws Exception {
        // Given
        when(symptomService.getAllSymptoms()).thenReturn(Collections.singletonList(mockSymptom));

        // When & Then
        mockMvc.perform(get("/health/symptoms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].name").value("头痛"))
                .andExpect(jsonPath("$.data[0].category").value("神经系统"));

        verify(symptomService).getAllSymptoms();
    }

    @Test
    @DisplayName("GET /health/symptoms/category/{category} - 按分类获取症状成功")
    void testGetSymptomsByCategory_Success() throws Exception {
        // Given
        when(symptomService.getSymptomsByCategory("神经系统")).thenReturn(Collections.singletonList(mockSymptom));

        // When & Then
        mockMvc.perform(get("/health/symptoms/category/神经系统"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].category").value("神经系统"));

        verify(symptomService).getSymptomsByCategory("神经系统");
    }

    @Test
    @DisplayName("GET /health/symptoms/body-part/{bodyPart} - 按身体部位获取症状成功")
    void testGetSymptomsByBodyPart_Success() throws Exception {
        // Given
        when(symptomService.getSymptomsByBodyPart("头部")).thenReturn(Collections.singletonList(mockSymptom));

        // When & Then
        mockMvc.perform(get("/health/symptoms/body-part/头部"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].bodyPart").value("头部"));

        verify(symptomService).getSymptomsByBodyPart("头部");
    }

    @Test
    @DisplayName("POST /health/symptoms/search - 搜索症状成功")
    void testSearchSymptoms_Success() throws Exception {
        // Given
        SymptomSearchRequest request = new SymptomSearchRequest();
        request.setName("头痛");

        when(symptomService.searchSymptoms(any(SymptomSearchRequest.class)))
                .thenReturn(Collections.singletonList(mockSymptom));

        // When & Then
        mockMvc.perform(post("/health/symptoms/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].name").value("头痛"));

        verify(symptomService).searchSymptoms(any(SymptomSearchRequest.class));
    }

    @Test
    @DisplayName("GET /health/symptoms/{id} - 根据ID获取症状详情成功")
    void testGetSymptomById_Success() throws Exception {
        // Given
        when(symptomService.getSymptomById(1L)).thenReturn(mockSymptom);

        // When & Then
        mockMvc.perform(get("/health/symptoms/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.name").value("头痛"));

        verify(symptomService).getSymptomById(1L);
    }
}
