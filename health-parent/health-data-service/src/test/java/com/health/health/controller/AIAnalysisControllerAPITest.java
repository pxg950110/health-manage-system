package com.health.health.controller;

import com.health.health.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.common.dto.PageResult;
import com.health.health.dto.AIAnalysisDTO;
import com.health.health.dto.RiskAssessmentRequest;
import com.health.health.service.AIAnalysisService;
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

import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * AI分析记录控制器API测试
 */
@WebMvcTest(controllers = AIAnalysisController.class,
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
@DisplayName("AI分析记录控制器测试")
class AIAnalysisControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AIAnalysisService aiAnalysisService;

    private AIAnalysisDTO mockAnalysis;

    @BeforeEach
    void setUp() {
        mockAnalysis = new AIAnalysisDTO();
        mockAnalysis.setId(1L);
        mockAnalysis.setAnalysisType("RISK_ASSESSMENT");
        mockAnalysis.setResult("低风险");
        mockAnalysis.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("GET /health/analyses - 获取AI分析记录列表成功")
    void testGetAnalyses_Success() throws Exception {
        // Given
        PageResult<AIAnalysisDTO> pageResult = new PageResult<>();
        pageResult.setRecords(Collections.singletonList(mockAnalysis));
        pageResult.setTotal(1L);
        pageResult.setPage(1);
        pageResult.setSize(10);

        when(aiAnalysisService.getAnalyses(1, 10, null)).thenReturn(pageResult);

        // When & Then
        mockMvc.perform(get("/health/analyses")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1L))
                .andExpect(jsonPath("$.data.records[0].analysisType").value("RISK_ASSESSMENT"));

        verify(aiAnalysisService).getAnalyses(1, 10, null);
    }

    @Test
    @DisplayName("GET /health/analyses - 按类型过滤获取AI分析记录成功")
    void testGetAnalyses_WithFilter_Success() throws Exception {
        // Given
        PageResult<AIAnalysisDTO> pageResult = new PageResult<>();
        pageResult.setRecords(Collections.singletonList(mockAnalysis));
        pageResult.setTotal(1L);
        pageResult.setPage(1);
        pageResult.setSize(10);

        when(aiAnalysisService.getAnalyses(1, 10, "RISK_ASSESSMENT")).thenReturn(pageResult);

        // When & Then
        mockMvc.perform(get("/health/analyses")
                        .param("current", "1")
                        .param("size", "10")
                        .param("analysisType", "RISK_ASSESSMENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(aiAnalysisService).getAnalyses(1, 10, "RISK_ASSESSMENT");
    }

    @Test
    @DisplayName("GET /health/analyses/{analysisId} - 获取AI分析记录详情成功")
    void testGetAnalysis_Success() throws Exception {
        // Given
        when(aiAnalysisService.getAnalysisById(1L)).thenReturn(mockAnalysis);

        // When & Then
        mockMvc.perform(get("/health/analyses/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.analysisType").value("RISK_ASSESSMENT"));

        verify(aiAnalysisService).getAnalysisById(1L);
    }

    @Test
    @DisplayName("POST /health/analyses/risk-assessment - 执行风险评估成功")
    void testPerformRiskAssessment_Success() throws Exception {
        // Given
        RiskAssessmentRequest request = new RiskAssessmentRequest();
        request.setAssessmentData("{\"age\": 35, \"gender\": \"M\"}");

        AIAnalysisDTO newAnalysis = new AIAnalysisDTO();
        newAnalysis.setId(2L);
        newAnalysis.setAnalysisType("RISK_ASSESSMENT");
        newAnalysis.setResult("综合评估：低风险");

        when(aiAnalysisService.performRiskAssessment(any(RiskAssessmentRequest.class)))
                .thenReturn(newAnalysis);

        // When & Then
        mockMvc.perform(post("/health/analyses/risk-assessment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("风险评估完成"))
                .andExpect(jsonPath("$.data.id").value(2L));

        verify(aiAnalysisService).performRiskAssessment(any(RiskAssessmentRequest.class));
    }
}
