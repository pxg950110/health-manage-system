package com.health.health.controller;

import com.health.health.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.CdrPrescriptionResponseDTO;
import com.health.health.dto.CdrPrescriptionSyncDTO;
import com.health.health.dto.MedicationReminderDTO;
import com.health.health.service.CdrPrescriptionSyncService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * CDR处方数据同步控制器API测试
 */
@WebMvcTest(controllers = CdrPrescriptionController.class,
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
@DisplayName("CDR处方数据同步控制器测试")
class CdrPrescriptionControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CdrPrescriptionSyncService cdrPrescriptionSyncService;

    private CdrPrescriptionSyncDTO mockPrescriptionSyncRequest;
    private CdrPrescriptionResponseDTO mockPrescriptionResponse;

    @BeforeEach
    void setUp() {
        mockPrescriptionSyncRequest = new CdrPrescriptionSyncDTO();
        mockPrescriptionSyncRequest.setPrescriptionId("RX001");
        mockPrescriptionSyncRequest.setPatientId("P001");
        mockPrescriptionSyncRequest.setPrescriptionDate(LocalDate.now());

        mockPrescriptionResponse = new CdrPrescriptionResponseDTO();
        mockPrescriptionResponse.setPrescriptionId("RX001");
        mockPrescriptionResponse.setPatientId("P001");
    }

    @Test
    @DisplayName("POST /api/cdr/prescription/sync - 同步单条处方记录成功")
    void testSyncPrescription_Success() throws Exception {
        // Given
        CdrPrescriptionSyncService.PrescriptionSyncResult syncResult =
                new CdrPrescriptionSyncService.PrescriptionSyncResult(
                        mockPrescriptionResponse, Collections.emptyList(),
                        Collections.emptyList(), 1);

        when(cdrPrescriptionSyncService.syncPrescription(any(CdrPrescriptionSyncDTO.class)))
                .thenReturn(syncResult);

        // When & Then
        mockMvc.perform(post("/api/cdr/prescription/sync")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockPrescriptionSyncRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("处方同步成功"));

        verify(cdrPrescriptionSyncService).syncPrescription(any(CdrPrescriptionSyncDTO.class));
    }

    @Test
    @DisplayName("POST /api/cdr/prescription/batch-sync - 批量同步处方记录成功")
    void testBatchSyncPrescription_Success() throws Exception {
        // Given
        List<CdrPrescriptionSyncDTO> requests = Collections.singletonList(mockPrescriptionSyncRequest);

        CdrPrescriptionSyncService.BatchPrescriptionSyncResult batchResult =
                new CdrPrescriptionSyncService.BatchPrescriptionSyncResult(
                        1, 1, 0, Collections.emptyList());

        when(cdrPrescriptionSyncService.batchSyncPrescription(any())).thenReturn(batchResult);

        // When & Then
        mockMvc.perform(post("/api/cdr/prescription/batch-sync")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requests)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("批量同步全部成功"));

        verify(cdrPrescriptionSyncService).batchSyncPrescription(any());
    }

    @Test
    @DisplayName("GET /api/cdr/prescription/patient/{patientId} - 查询患者处方历史成功")
    void testGetPatientPrescriptionHistory_Success() throws Exception {
        // Given
        when(cdrPrescriptionSyncService.getPatientPrescriptionHistory(eq("P001"), isNull(), isNull()))
                .thenReturn(Collections.singletonList(mockPrescriptionResponse));

        // When & Then
        mockMvc.perform(get("/api/cdr/prescription/patient/P001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].prescriptionId").value("RX001"));

        verify(cdrPrescriptionSyncService).getPatientPrescriptionHistory(eq("P001"), isNull(), isNull());
    }

    @Test
    @DisplayName("GET /api/cdr/prescription/{prescriptionId} - 获取处方详情成功")
    void testGetPrescriptionDetail_Success() throws Exception {
        // Given
        when(cdrPrescriptionSyncService.getPrescriptionDetail("RX001")).thenReturn(mockPrescriptionResponse);

        // When & Then
        mockMvc.perform(get("/api/cdr/prescription/RX001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.prescriptionId").value("RX001"));

        verify(cdrPrescriptionSyncService).getPrescriptionDetail("RX001");
    }

    @Test
    @DisplayName("GET /api/cdr/prescription/patient/{patientId}/current - 获取患者当前有效处方成功")
    void testGetCurrentPrescriptions_Success() throws Exception {
        // Given
        when(cdrPrescriptionSyncService.getCurrentPrescriptions("P001"))
                .thenReturn(Collections.singletonList(mockPrescriptionResponse));

        // When & Then
        mockMvc.perform(get("/api/cdr/prescription/patient/P001/current"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].prescriptionId").value("RX001"));

        verify(cdrPrescriptionSyncService).getCurrentPrescriptions("P001");
    }

    @Test
    @DisplayName("GET /api/cdr/prescription/patient/{patientId}/reminders - 获取患者用药提醒列表成功")
    void testGetPatientMedicationReminders_Success() throws Exception {
        // Given
        MedicationReminderDTO reminder = new MedicationReminderDTO();
        reminder.setReminderId("REM001");
        reminder.setDrugName("阿司匹林");

        when(cdrPrescriptionSyncService.getPatientMedicationReminders("P001"))
                .thenReturn(Collections.singletonList(reminder));

        // When & Then
        mockMvc.perform(get("/api/cdr/prescription/patient/P001/reminders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].drugName").value("阿司匹林"));

        verify(cdrPrescriptionSyncService).getPatientMedicationReminders("P001");
    }

    @Test
    @DisplayName("DELETE /api/cdr/prescription/{prescriptionId} - 删除处方记录成功")
    void testDeletePrescription_Success() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/cdr/prescription/RX001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("处方记录删除成功"));

        verify(cdrPrescriptionSyncService).deletePrescription("RX001");
    }
}
