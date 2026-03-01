package com.health.health.controller;

import com.health.health.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.DiseaseDetailDTO;
import com.health.health.dto.DiseaseTypeDTO;
import com.health.health.service.DiseaseRelationService;
import com.health.health.service.DiseaseTypeService;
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

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 疾病类型控制器API测试
 */
@WebMvcTest(controllers = DiseaseTypeController.class,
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
@DisplayName("疾病类型控制器测试")
class DiseaseTypeControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DiseaseTypeService diseaseTypeService;

    @MockBean
    private DiseaseRelationService diseaseRelationService;

    private DiseaseTypeDTO mockDiseaseType;

    @BeforeEach
    void setUp() {
        mockDiseaseType = new DiseaseTypeDTO();
        mockDiseaseType.setId(1L);
        mockDiseaseType.setName("高血压");
        mockDiseaseType.setCategory("心血管疾病");
    }

    @Test
    @DisplayName("GET /health/diseases - 获取所有疾病类型成功")
    void testGetAllDiseaseTypes_Success() throws Exception {
        // Given
        when(diseaseTypeService.getAllDiseaseTypes()).thenReturn(Collections.singletonList(mockDiseaseType));

        // When & Then
        mockMvc.perform(get("/health/diseases"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].name").value("高血压"))
                .andExpect(jsonPath("$.data[0].category").value("心血管疾病"));

        verify(diseaseTypeService).getAllDiseaseTypes();
    }

    @Test
    @DisplayName("GET /health/diseases/category/{category} - 按分类获取疾病类型成功")
    void testGetDiseaseTypesByCategory_Success() throws Exception {
        // Given
        when(diseaseTypeService.getDiseaseTypesByCategory("心血管疾病"))
                .thenReturn(Collections.singletonList(mockDiseaseType));

        // When & Then
        mockMvc.perform(get("/health/diseases/category/心血管疾病"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].category").value("心血管疾病"));

        verify(diseaseTypeService).getDiseaseTypesByCategory("心血管疾病");
    }

    @Test
    @DisplayName("GET /health/diseases/{id} - 根据ID获取疾病类型详情成功")
    void testGetDiseaseTypeById_Success() throws Exception {
        // Given
        when(diseaseTypeService.getDiseaseTypeById(1L)).thenReturn(mockDiseaseType);

        // When & Then
        mockMvc.perform(get("/health/diseases/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.name").value("高血压"));

        verify(diseaseTypeService).getDiseaseTypeById(1L);
    }

    @Test
    @DisplayName("GET /health/diseases/name/{name} - 按名称获取疾病类型成功")
    void testGetDiseaseTypeByName_Success() throws Exception {
        // Given
        when(diseaseTypeService.getDiseaseTypeByName("高血压")).thenReturn(mockDiseaseType);

        // When & Then
        mockMvc.perform(get("/health/diseases/name/高血压"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("高血压"));

        verify(diseaseTypeService).getDiseaseTypeByName("高血压");
    }

    @Test
    @DisplayName("GET /health/diseases/{id}/detail - 获取疾病完整详情成功")
    void testGetDiseaseDetail_Success() throws Exception {
        // Given
        DiseaseDetailDTO mockDetail = new DiseaseDetailDTO();
        mockDetail.setId(1L);
        mockDetail.setName("高血压");
        mockDetail.setCategory("心血管疾病");

        when(diseaseRelationService.getDiseaseWithAllDetails(1L)).thenReturn(mockDetail);

        // When & Then
        mockMvc.perform(get("/health/diseases/1/detail"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(diseaseRelationService).getDiseaseWithAllDetails(1L);
    }
}
