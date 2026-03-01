package com.health.health.controller;

import com.health.health.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.CdrExamOrderSyncDTO;
import com.health.health.dto.CdrExamReportResponseDTO;
import com.health.health.dto.CdrExamReportSyncDTO;
import com.health.health.service.CdrExamSyncService;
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
 * CDR检查报告同步控制器API测试
 */
@WebMvcTest(controllers = CdrExamController.class,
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
@DisplayName("CDR检查报告同步控制器测试")
class CdrExamControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CdrExamSyncService cdrExamSyncService;

    private CdrExamReportSyncDTO mockReportSyncRequest;
    private CdrExamOrderSyncDTO mockOrderSyncRequest;
    private CdrExamReportResponseDTO mockReportResponse;

    @BeforeEach
    void setUp() {
        mockReportSyncRequest = new CdrExamReportSyncDTO();
        mockReportSyncRequest.setReportNo("RPT001");
        mockReportSyncRequest.setPatientId("P001");
        mockReportSyncRequest.setExamType("CT");
        mockReportSyncRequest.setReportDate(LocalDate.now());

        mockOrderSyncRequest = new CdrExamOrderSyncDTO();
        mockOrderSyncRequest.setOrderNo("ORD001");
        mockOrderSyncRequest.setPatientId("P001");
        mockOrderSyncRequest.setOrderDate(LocalDate.now());

        mockReportResponse = new CdrExamReportResponseDTO();
        mockReportResponse.setReportNo("RPT001");
        mockReportResponse.setExamType("CT");
    }

    @Test
    @DisplayName("POST /api/cdr/exam/report/sync - 同步单条检查报告成功")
    void testSyncExamReport_Success() throws Exception {
        // Given
        CdrExamSyncService.ExamReportSyncResult syncResult =
                new CdrExamSyncService.ExamReportSyncResult(
                        mockReportResponse, false, Collections.emptyList());

        when(cdrExamSyncService.syncExamReport(any(CdrExamReportSyncDTO.class)))
                .thenReturn(syncResult);

        // When & Then
        mockMvc.perform(post("/api/cdr/exam/report/sync")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockReportSyncRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("检查报告同步成功"));

        verify(cdrExamSyncService).syncExamReport(any(CdrExamReportSyncDTO.class));
    }

    @Test
    @DisplayName("POST /api/cdr/exam/report/batch-sync - 批量同步检查报告成功")
    void testBatchSyncExamReport_Success() throws Exception {
        // Given
        List<CdrExamReportSyncDTO> requests = Collections.singletonList(mockReportSyncRequest);

        CdrExamSyncService.BatchExamReportSyncResult batchResult =
                new CdrExamSyncService.BatchExamReportSyncResult(
                        1, 1, 0, Collections.emptyList(), Collections.emptyList());

        when(cdrExamSyncService.batchSyncExamReport(any())).thenReturn(batchResult);

        // When & Then
        mockMvc.perform(post("/api/cdr/exam/report/batch-sync")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requests)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("批量同步全部成功"));

        verify(cdrExamSyncService).batchSyncExamReport(any());
    }

    @Test
    @DisplayName("POST /api/cdr/exam/order/sync - 同步检查申请单成功")
    void testSyncExamOrder_Success() throws Exception {
        // Given
        CdrExamSyncService.ExamOrderSyncResult syncResult =
                new CdrExamSyncService.ExamOrderSyncResult(
                        "1", "ORD001", true);

        when(cdrExamSyncService.syncExamOrder(any(CdrExamOrderSyncDTO.class)))
                .thenReturn(syncResult);

        // When & Then
        mockMvc.perform(post("/api/cdr/exam/order/sync")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockOrderSyncRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("检查申请创建成功"));

        verify(cdrExamSyncService).syncExamOrder(any(CdrExamOrderSyncDTO.class));
    }

    @Test
    @DisplayName("GET /api/cdr/exam/report/patient/{patientId} - 查询患者检查历史成功")
    void testGetPatientExamHistory_Success() throws Exception {
        // Given
        when(cdrExamSyncService.getPatientExamHistory(eq("P001"), isNull(), isNull()))
                .thenReturn(Collections.singletonList(mockReportResponse));

        // When & Then
        mockMvc.perform(get("/api/cdr/exam/report/patient/P001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].reportNo").value("RPT001"));

        verify(cdrExamSyncService).getPatientExamHistory(eq("P001"), isNull(), isNull());
    }

    @Test
    @DisplayName("GET /api/cdr/exam/report/{reportNo} - 获取检查报告详情成功")
    void testGetExamReportDetail_Success() throws Exception {
        // Given
        when(cdrExamSyncService.getExamReportDetail("RPT001")).thenReturn(mockReportResponse);

        // When & Then
        mockMvc.perform(get("/api/cdr/exam/report/RPT001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.reportNo").value("RPT001"));

        verify(cdrExamSyncService).getExamReportDetail("RPT001");
    }

    @Test
    @DisplayName("DELETE /api/cdr/exam/report/{reportNo} - 删除检查报告成功")
    void testDeleteExamReport_Success() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/cdr/exam/report/RPT001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("检查报告删除成功"));

        verify(cdrExamSyncService).deleteExamReport("RPT001");
    }

    @Test
    @DisplayName("GET /api/cdr/exam/parse-part - 解析检查部位成功")
    void testParseExamPart_Success() throws Exception {
        // Given
        when(cdrExamSyncService.parseExamPart("胸部;腹部"))
                .thenReturn(List.of("胸部", "腹部"));

        // When & Then
        mockMvc.perform(get("/api/cdr/exam/parse-part")
                        .param("examPart", "胸部;腹部"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0]").value("胸部"));

        verify(cdrExamSyncService).parseExamPart("胸部;腹部");
    }
}
