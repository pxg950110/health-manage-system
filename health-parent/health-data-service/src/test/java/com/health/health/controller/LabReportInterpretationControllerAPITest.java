package com.health.health.controller;

import com.health.health.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.*;
import com.health.health.service.LabReportInterpretationService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 检验报告智能解读控制器API测试
 */
@WebMvcTest(controllers = LabReportInterpretationController.class,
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
@DisplayName("检验报告智能解读控制器测试")
class LabReportInterpretationControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LabReportInterpretationService interpretationService;

    private LabInterpretationDTO mockInterpretation;
    private LabReferenceRangeDTO mockReferenceRange;

    @BeforeEach
    void setUp() {
        mockInterpretation = new LabInterpretationDTO();
        mockInterpretation.setReportNo("RPT001");
        mockInterpretation.setPatientId("P001");
        mockInterpretation.setAbnormalCount(2);
        mockInterpretation.setCriticalCount(0);

        mockReferenceRange = new LabReferenceRangeDTO();
        mockReferenceRange.setItemCode("WBC");
        mockReferenceRange.setDefaultReferenceRange("4.0-10.0");
        mockReferenceRange.setUnit("10^9/L");
    }

    @Test
    @DisplayName("GET /api/cdr/lab/report/{reportNo}/interpretation - 获取检验报告解读成功")
    void testGetReportInterpretation_Success() throws Exception {
        // Given
        when(interpretationService.interpretReport("RPT001")).thenReturn(mockInterpretation);

        // When & Then
        mockMvc.perform(get("/api/cdr/lab/report/RPT001/interpretation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("检验报告解读获取成功"))
                .andExpect(jsonPath("$.data.reportNo").value("RPT001"));

        verify(interpretationService).interpretReport("RPT001");
    }

    @Test
    @DisplayName("GET /api/cdr/lab/report/{reportNo}/interpretation/detail - 获取检验报告解读(完整参数)成功")
    void testGetReportInterpretationDetail_Success() throws Exception {
        // Given
        when(interpretationService.interpretReport(eq("RPT001"), eq("P001"), eq(true), eq(true)))
                .thenReturn(mockInterpretation);

        // When & Then
        mockMvc.perform(get("/api/cdr/lab/report/RPT001/interpretation/detail")
                        .param("patientId", "P001")
                        .param("includeTrend", "true")
                        .param("includeAdvice", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(interpretationService).interpretReport(eq("RPT001"), eq("P001"), eq(true), eq(true));
    }

    @Test
    @DisplayName("POST /api/cdr/lab/report/interpret - 提交报告进行解读成功")
    void testInterpretLabReport_Success() throws Exception {
        // Given
        LabReportInterpretRequest request = new LabReportInterpretRequest();
        request.setReportNo("RPT001");
        request.setPatientId("P001");

        when(interpretationService.interpretLabResults(any(LabReportInterpretRequest.class)))
                .thenReturn(mockInterpretation);

        // When & Then
        mockMvc.perform(post("/api/cdr/lab/report/interpret")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(interpretationService).interpretLabResults(any(LabReportInterpretRequest.class));
    }

    @Test
    @DisplayName("GET /api/cdr/lab/item/{itemCode}/reference - 获取项目参考范围成功")
    void testGetItemReferenceRange_Success() throws Exception {
        // Given
        when(interpretationService.getItemReferenceRange("WBC")).thenReturn(mockReferenceRange);

        // When & Then
        mockMvc.perform(get("/api/cdr/lab/item/WBC/reference"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.itemCode").value("WBC"));

        verify(interpretationService).getItemReferenceRange("WBC");
    }

    @Test
    @DisplayName("GET /api/cdr/lab/item/analyze - 分析单个检验项目成功")
    void testAnalyzeSingleItem_Success() throws Exception {
        // Given
        LabItemAnalysisDTO analysis = new LabItemAnalysisDTO();
        analysis.setItemCode("WBC");
        analysis.setIsAbnormal(false);

        when(interpretationService.analyzeItem(eq("WBC"), eq(null), eq("5.5"), eq(null), eq(null), eq(null)))
                .thenReturn(analysis);

        // When & Then
        mockMvc.perform(get("/api/cdr/lab/item/analyze")
                        .param("itemCode", "WBC")
                        .param("resultValue", "5.5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.itemCode").value("WBC"));

        verify(interpretationService).analyzeItem(eq("WBC"), eq(null), eq("5.5"), eq(null), eq(null), eq(null));
    }

    @Test
    @DisplayName("POST /api/cdr/lab/report/batch-interpret - 批量解读检验报告成功")
    void testBatchInterpretReports_Success() throws Exception {
        // Given
        String requestJson = "{\"reportNos\":[\"RPT001\",\"RPT002\"]}";

        when(interpretationService.batchInterpretReports(any()))
                .thenReturn(Collections.singletonList(mockInterpretation));

        // When & Then
        mockMvc.perform(post("/api/cdr/lab/report/batch-interpret")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(interpretationService).batchInterpretReports(any());
    }
}
