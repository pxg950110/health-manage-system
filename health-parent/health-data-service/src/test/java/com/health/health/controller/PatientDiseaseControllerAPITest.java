package com.health.health.controller;

import com.health.health.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.CreatePatientDiseaseRequest;
import com.health.health.dto.PatientDiseaseDTO;
import com.health.health.service.DiseaseRelationService;
import com.health.health.service.PatientDiseaseService;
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

import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 患者疾病记录控制器API测试
 */
@WebMvcTest(controllers = PatientDiseaseController.class,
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
@DisplayName("患者疾病记录控制器测试")
class PatientDiseaseControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PatientDiseaseService patientDiseaseService;

    @MockBean
    private DiseaseRelationService diseaseRelationService;

    private PatientDiseaseDTO mockDisease;

    @BeforeEach
    void setUp() {
        mockDisease = new PatientDiseaseDTO();
        mockDisease.setId(1L);
        mockDisease.setDiseaseId(10L);
        mockDisease.setDiseaseName("高血压");
        mockDisease.setDiagnosisDate(LocalDate.now());
        mockDisease.setIsActive(true);
    }

    @Test
    @DisplayName("GET /health/patient/diseases - 获取患者疾病记录成功")
    void testGetPatientDiseases_Success() throws Exception {
        // Given
        when(patientDiseaseService.getPatientDiseases()).thenReturn(Collections.singletonList(mockDisease));

        // When & Then
        mockMvc.perform(get("/health/patient/diseases"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].diseaseName").value("高血压"));

        verify(patientDiseaseService).getPatientDiseases();
    }

    @Test
    @DisplayName("GET /health/patient/diseases/active - 获取活动性疾病成功")
    void testGetActiveDiseases_Success() throws Exception {
        // Given
        when(patientDiseaseService.getActiveDiseases()).thenReturn(Collections.singletonList(mockDisease));

        // When & Then
        mockMvc.perform(get("/health/patient/diseases/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].isActive").value(true));

        verify(patientDiseaseService).getActiveDiseases();
    }

    @Test
    @DisplayName("POST /health/patient/diseases - 添加疾病记录成功")
    void testAddPatientDisease_Success() throws Exception {
        // Given
        CreatePatientDiseaseRequest request = new CreatePatientDiseaseRequest();
        request.setDiseaseId(10L);
        request.setDiagnosisDate(LocalDate.now());
        request.setNotes("新诊断");

        PatientDiseaseDTO newDisease = new PatientDiseaseDTO();
        newDisease.setId(2L);
        newDisease.setDiseaseName("糖尿病");

        when(patientDiseaseService.addPatientDisease(any(CreatePatientDiseaseRequest.class)))
                .thenReturn(newDisease);

        // When & Then
        mockMvc.perform(post("/health/patient/diseases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("疾病记录添加成功"))
                .andExpect(jsonPath("$.data.id").value(2L));

        verify(patientDiseaseService).addPatientDisease(any(CreatePatientDiseaseRequest.class));
    }

    @Test
    @DisplayName("PUT /health/patient/diseases/{id} - 更新疾病记录成功")
    void testUpdatePatientDisease_Success() throws Exception {
        // Given
        CreatePatientDiseaseRequest request = new CreatePatientDiseaseRequest();
        request.setDiseaseId(10L);
        request.setNotes("更新备注");

        PatientDiseaseDTO updatedDisease = new PatientDiseaseDTO();
        updatedDisease.setId(1L);
        updatedDisease.setNotes("更新备注");

        when(patientDiseaseService.updatePatientDisease(eq(1L), any(CreatePatientDiseaseRequest.class)))
                .thenReturn(updatedDisease);

        // When & Then
        mockMvc.perform(put("/health/patient/diseases/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("疾病记录更新成功"));

        verify(patientDiseaseService).updatePatientDisease(eq(1L), any(CreatePatientDiseaseRequest.class));
    }

    @Test
    @DisplayName("DELETE /health/patient/diseases/{id} - 停用疾病记录成功")
    void testDeactivatePatientDisease_Success() throws Exception {
        // When & Then
        mockMvc.perform(delete("/health/patient/diseases/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(patientDiseaseService).deactivatePatientDisease(1L);
    }
}
