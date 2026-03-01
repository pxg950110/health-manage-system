package com.health.health.controller;

import com.health.health.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.*;
import com.health.health.service.CdrDiagnosisSyncService;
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
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * CDR诊断数据同步控制器API测试
 */
@WebMvcTest(controllers = CdrDiagnosisController.class,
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
@DisplayName("CDR诊断数据同步控制器测试")
class CdrDiagnosisControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CdrDiagnosisSyncService cdrDiagnosisSyncService;

    private CdrDiagnosisSyncDTO mockSyncRequest;
    private CdrDiagnosisResponseDTO mockDiagnosisResponse;

    @BeforeEach
    void setUp() {
        mockSyncRequest = new CdrDiagnosisSyncDTO();
        mockSyncRequest.setPatientId("P001");
        mockSyncRequest.setDiagnosisCode("I10");
        mockSyncRequest.setDiagnosisName("高血压");
        mockSyncRequest.setDiagnosisDate(LocalDate.now());

        mockDiagnosisResponse = new CdrDiagnosisResponseDTO();
        mockDiagnosisResponse.setDiagnosisId("D001");
        mockDiagnosisResponse.setDiagnosisName("高血压");
    }

    @Test
    @DisplayName("POST /api/cdr/diagnosis/sync - 同步单条诊断成功")
    void testSyncDiagnosis_Success() throws Exception {
        // Given
        CdrDiagnosisSyncService.DiagnosisSyncResult syncResult =
                new CdrDiagnosisSyncService.DiagnosisSyncResult(
                        mockDiagnosisResponse, null);

        when(cdrDiagnosisSyncService.syncDiagnosis(any(CdrDiagnosisSyncDTO.class)))
                .thenReturn(syncResult);

        // When & Then
        mockMvc.perform(post("/api/cdr/diagnosis/sync")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockSyncRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("诊断同步成功"));

        verify(cdrDiagnosisSyncService).syncDiagnosis(any(CdrDiagnosisSyncDTO.class));
    }

    @Test
    @DisplayName("POST /api/cdr/diagnosis/batch-sync - 批量同步诊断成功")
    void testBatchSyncDiagnosis_Success() throws Exception {
        // Given
        List<CdrDiagnosisSyncDTO> requests = Collections.singletonList(mockSyncRequest);

        CdrDiagnosisSyncService.BatchDiagnosisSyncResult batchResult =
                new CdrDiagnosisSyncService.BatchDiagnosisSyncResult(
                        1, 1, 0,
                        Collections.singletonList(new CdrDiagnosisSyncService.DiagnosisSyncResult(
                                mockDiagnosisResponse, null)),
                        Collections.emptyList());

        when(cdrDiagnosisSyncService.batchSyncDiagnosis(any())).thenReturn(batchResult);

        // When & Then
        mockMvc.perform(post("/api/cdr/diagnosis/batch-sync")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requests)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("批量同步全部成功"));

        verify(cdrDiagnosisSyncService).batchSyncDiagnosis(any());
    }

    @Test
    @DisplayName("GET /api/cdr/diagnosis/patient/{patientId} - 查询患者诊断历史成功")
    void testGetPatientDiagnosisHistory_Success() throws Exception {
        // Given
        when(cdrDiagnosisSyncService.getPatientDiagnosisHistory("P001"))
                .thenReturn(Collections.singletonList(mockDiagnosisResponse));

        // When & Then
        mockMvc.perform(get("/api/cdr/diagnosis/patient/P001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].diagnosisId").value("D001"));

        verify(cdrDiagnosisSyncService).getPatientDiagnosisHistory("P001");
    }

    @Test
    @DisplayName("GET /api/cdr/diagnosis/{diagnosisId} - 获取诊断详情成功")
    void testGetDiagnosisDetail_Success() throws Exception {
        // Given
        when(cdrDiagnosisSyncService.getDiagnosisDetail("D001")).thenReturn(mockDiagnosisResponse);

        // When & Then
        mockMvc.perform(get("/api/cdr/diagnosis/D001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.diagnosisId").value("D001"));

        verify(cdrDiagnosisSyncService).getDiagnosisDetail("D001");
    }

    @Test
    @DisplayName("DELETE /api/cdr/diagnosis/{diagnosisId} - 删除诊断记录成功")
    void testDeleteDiagnosis_Success() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/cdr/diagnosis/D001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("诊断记录删除成功"));

        verify(cdrDiagnosisSyncService).deleteDiagnosis("D001");
    }

    @Test
    @DisplayName("GET /api/cdr/diagnosis/validate-icd - 验证ICD编码成功")
    void testValidateIcdCode_Success() throws Exception {
        // Given
        IcdCodeValidateResultDTO validationResult = new IcdCodeValidateResultDTO();
        validationResult.setValid(true);
        validationResult.setIcdCode("I10");
        validationResult.setStandardName("高血压");

        when(cdrDiagnosisSyncService.validateIcdCode("I10", null)).thenReturn(validationResult);

        // When & Then
        mockMvc.perform(get("/api/cdr/diagnosis/validate-icd")
                        .param("icdCode", "I10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.valid").value(true));

        verify(cdrDiagnosisSyncService).validateIcdCode("I10", null);
    }
}
