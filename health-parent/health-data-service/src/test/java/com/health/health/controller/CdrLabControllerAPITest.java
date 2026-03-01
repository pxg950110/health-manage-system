package com.health.health.controller;

import com.health.health.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.*;
import com.health.health.service.CdrLabSyncService;
import com.health.health.service.LabAlertService;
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
 * CDR检验报告同步控制器API测试
 */
@WebMvcTest(controllers = CdrLabController.class,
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
@DisplayName("CDR检验报告同步控制器测试")
class CdrLabControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CdrLabSyncService cdrLabSyncService;

    @MockBean
    private LabAlertService labAlertService;

    private CdrLabReportSyncDTO mockLabSyncRequest;
    private CdrLabReportResponseDTO mockLabReportResponse;

    @BeforeEach
    void setUp() {
        mockLabSyncRequest = new CdrLabReportSyncDTO();
        mockLabSyncRequest.setReportNo("LAB001");
        mockLabSyncRequest.setPatientId("P001");
        mockLabSyncRequest.setExamType("血常规");
        mockLabSyncRequest.setReportDate(LocalDate.now());

        mockLabReportResponse = new CdrLabReportResponseDTO();
        mockLabReportResponse.setReportNo("LAB001");
        mockLabReportResponse.setExamType("血常规");
    }

    @Test
    @DisplayName("POST /api/cdr/lab/report/sync - 同步单条检验报告成功")
    void testSyncLabReport_Success() throws Exception {
        // Given
        CdrLabSyncService.LabReportSyncResult syncResult =
                new CdrLabSyncService.LabReportSyncResult(
                        mockLabReportResponse, Collections.emptyList(), 0, 0);

        when(cdrLabSyncService.syncLabReport(any(CdrLabReportSyncDTO.class)))
                .thenReturn(syncResult);

        // When & Then
        mockMvc.perform(post("/api/cdr/lab/report/sync")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockLabSyncRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("检验报告同步成功"));

        verify(cdrLabSyncService).syncLabReport(any(CdrLabReportSyncDTO.class));
    }

    @Test
    @DisplayName("POST /api/cdr/lab/report/batch-sync - 批量同步检验报告成功")
    void testBatchSyncLabReport_Success() throws Exception {
        // Given
        List<CdrLabReportSyncDTO> requests = Collections.singletonList(mockLabSyncRequest);

        CdrLabSyncService.BatchLabReportSyncResult batchResult =
                new CdrLabSyncService.BatchLabReportSyncResult(
                        1, 1, 0, Collections.emptyList(), Collections.emptyList());

        when(cdrLabSyncService.batchSyncLabReport(any())).thenReturn(batchResult);

        // When & Then
        mockMvc.perform(post("/api/cdr/lab/report/batch-sync")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requests)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("批量同步全部成功"));

        verify(cdrLabSyncService).batchSyncLabReport(any());
    }

    @Test
    @DisplayName("GET /api/cdr/lab/report/patient/{patientId} - 查询患者检验历史成功")
    void testGetPatientLabHistory_Success() throws Exception {
        // Given
        when(cdrLabSyncService.getPatientLabHistory(eq("P001"), isNull(), isNull()))
                .thenReturn(Collections.singletonList(mockLabReportResponse));

        // When & Then
        mockMvc.perform(get("/api/cdr/lab/report/patient/P001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].reportNo").value("LAB001"));

        verify(cdrLabSyncService).getPatientLabHistory(eq("P001"), isNull(), isNull());
    }

    @Test
    @DisplayName("GET /api/cdr/lab/report/{reportNo} - 获取检验报告详情成功")
    void testGetLabReportDetail_Success() throws Exception {
        // Given
        when(cdrLabSyncService.getLabReportDetail("LAB001")).thenReturn(mockLabReportResponse);

        // When & Then
        mockMvc.perform(get("/api/cdr/lab/report/LAB001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.reportNo").value("LAB001"));

        verify(cdrLabSyncService).getLabReportDetail("LAB001");
    }

    @Test
    @DisplayName("DELETE /api/cdr/lab/report/{reportNo} - 删除检验报告成功")
    void testDeleteLabReport_Success() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/cdr/lab/report/LAB001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("检验报告删除成功"));

        verify(cdrLabSyncService).deleteLabReport("LAB001");
    }

    @Test
    @DisplayName("PUT /api/cdr/lab/alert/{alertId}/read - 标记预警为已读成功")
    void testMarkAlertAsRead_Success() throws Exception {
        // When & Then
        mockMvc.perform(put("/api/cdr/lab/alert/1/read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("预警已标记为已读"));

        verify(labAlertService).markAlertAsRead(1L);
    }

    @Test
    @DisplayName("POST /api/cdr/lab/alert-rule - 创建预警规则成功")
    void testCreateAlertRule_Success() throws Exception {
        // Given
        LabAlertRuleDTO ruleDTO = new LabAlertRuleDTO();
        ruleDTO.setItemCode("WBC");
        ruleDTO.setRuleName("白细胞异常预警");

        LabAlertRuleDTO createdRule = new LabAlertRuleDTO();
        createdRule.setId(1L);
        createdRule.setItemCode("WBC");

        when(labAlertService.createAlertRule(any(LabAlertRuleDTO.class))).thenReturn(createdRule);

        // When & Then
        mockMvc.perform(post("/api/cdr/lab/alert-rule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ruleDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("预警规则创建成功"));

        verify(labAlertService).createAlertRule(any(LabAlertRuleDTO.class));
    }

    @Test
    @DisplayName("GET /api/cdr/lab/is-critical - 判断是否为危急值成功")
    void testIsCriticalValue_Success() throws Exception {
        // Given
        when(labAlertService.isCriticalValue("WBC", "0.5")).thenReturn(true);

        // When & Then
        mockMvc.perform(get("/api/cdr/lab/is-critical")
                        .param("itemCode", "WBC")
                        .param("value", "0.5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));

        verify(labAlertService).isCriticalValue("WBC", "0.5");
    }
}
