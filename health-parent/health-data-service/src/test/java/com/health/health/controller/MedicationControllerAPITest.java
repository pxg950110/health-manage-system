package com.health.health.controller;

import com.health.health.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.MedicationDTO;
import com.health.health.dto.MedicationSearchRequest;
import com.health.health.service.MedicationService;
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
 * 药品控制器API测试
 */
@WebMvcTest(controllers = MedicationController.class,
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
@DisplayName("药品控制器测试")
class MedicationControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MedicationService medicationService;

    private MedicationDTO mockMedication;

    @BeforeEach
    void setUp() {
        mockMedication = new MedicationDTO();
        mockMedication.setId(1L);
        mockMedication.setName("阿司匹林");
        mockMedication.setGenericName("乙酰水杨酸");
        mockMedication.setCategory("解热镇痛药");
        mockMedication.setDosageForm("片剂");
    }

    @Test
    @DisplayName("GET /health/medications - 获取所有药品成功")
    void testGetAllMedications_Success() throws Exception {
        // Given
        when(medicationService.getAllMedications()).thenReturn(Collections.singletonList(mockMedication));

        // When & Then
        mockMvc.perform(get("/health/medications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].name").value("阿司匹林"))
                .andExpect(jsonPath("$.data[0].category").value("解热镇痛药"));

        verify(medicationService).getAllMedications();
    }

    @Test
    @DisplayName("GET /health/medications/category/{category} - 按分类获取药品成功")
    void testGetMedicationsByCategory_Success() throws Exception {
        // Given
        when(medicationService.getMedicationsByCategory("解热镇痛药"))
                .thenReturn(Collections.singletonList(mockMedication));

        // When & Then
        mockMvc.perform(get("/health/medications/category/解热镇痛药"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].category").value("解热镇痛药"));

        verify(medicationService).getMedicationsByCategory("解热镇痛药");
    }

    @Test
    @DisplayName("POST /health/medications/search - 搜索药品成功")
    void testSearchMedications_Success() throws Exception {
        // Given
        MedicationSearchRequest request = new MedicationSearchRequest();
        request.setName("阿司匹林");

        when(medicationService.searchMedications(any(MedicationSearchRequest.class)))
                .thenReturn(Collections.singletonList(mockMedication));

        // When & Then
        mockMvc.perform(post("/health/medications/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].name").value("阿司匹林"));

        verify(medicationService).searchMedications(any(MedicationSearchRequest.class));
    }

    @Test
    @DisplayName("GET /health/medications/{id} - 根据ID获取药品详情成功")
    void testGetMedicationById_Success() throws Exception {
        // Given
        when(medicationService.getMedicationById(1L)).thenReturn(mockMedication);

        // When & Then
        mockMvc.perform(get("/health/medications/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.name").value("阿司匹林"));

        verify(medicationService).getMedicationById(1L);
    }
}
