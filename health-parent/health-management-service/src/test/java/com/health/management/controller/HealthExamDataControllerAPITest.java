package com.health.management.controller;

import com.health.management.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.management.controller.HealthExamDataController.*;
import com.health.management.entity.HealthExam;
import com.health.management.service.HealthExamDataGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HealthExamDataController.class)
@ContextConfiguration(classes = TestConfig.class)
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@DisplayName("体检数据导入Controller测试")
class HealthExamDataControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private HealthExamDataGenerator dataGenerator;

    private HealthExam mockExam;

    @BeforeEach
    void setUp() {
        mockExam = new HealthExam();
        mockExam.setId(1L);
        mockExam.setPatientId(1L);
        mockExam.setExamNo("EXAM001");
        mockExam.setExamDate(LocalDate.now());
        mockExam.setTotalScore(new BigDecimal("85.5"));
        mockExam.setHealthAssessment("健康");
    }

    @Test
    @DisplayName("为患者生成完整体检数据 - 成功")
    void testGenerateExamData_Success() throws Exception {
        when(dataGenerator.generateFullHealthExam(eq(1L), any(LocalDate.class))).thenReturn(mockExam);

        mockMvc.perform(post("/management/health-exam/data/generate/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.patientId").value(1))
                .andExpect(jsonPath("$.data.examNo").value("EXAM001"));

        verify(dataGenerator).generateFullHealthExam(eq(1L), any(LocalDate.class));
    }

    @Test
    @DisplayName("为患者生成完整体检数据 - 指定日期")
    void testGenerateExamData_WithDate_Success() throws Exception {
        LocalDate examDate = LocalDate.of(2024, 1, 1);
        when(dataGenerator.generateFullHealthExam(eq(1L), eq(examDate))).thenReturn(mockExam);

        mockMvc.perform(post("/management/health-exam/data/generate/1")
                        .param("examDate", "2024-01-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(dataGenerator).generateFullHealthExam(eq(1L), eq(examDate));
    }

    @Test
    @DisplayName("批量生成体检数据 - 成功")
    void testGenerateBatch_Success() throws Exception {
        BatchGenerateRequest request = new BatchGenerateRequest();
        request.setPatientIds(List.of(1L, 2L, 3L));
        request.setExamDate(LocalDate.now());

        when(dataGenerator.generateFullHealthExam(any(), any())).thenReturn(mockExam);

        mockMvc.perform(post("/management/health-exam/data/generate-batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.totalCount").value(3));

        verify(dataGenerator).generateFullHealthExam(any(), any());
    }

    @Test
    @DisplayName("生成历史体检数据 - 成功")
    void testGenerateHistorical_Success() throws Exception {
        HistoricalGenerateRequest request = new HistoricalGenerateRequest();
        request.setPatientId(1L);
        request.setStartDate(LocalDate.now().minusYears(2));
        request.setEndDate(LocalDate.now());
        request.setIntervalMonths(6);

        HistoricalGenerationResult result = HistoricalGenerationResult.builder()
                .patientId(1L)
                .generatedCount(4)
                .examNos(List.of("EXAM001", "EXAM002", "EXAM003", "EXAM004"))
                .message("成功生成4条历史记录")
                .build();

        when(dataGenerator.generateHistoricalData(any(), any(), any(), any())).thenReturn(result);

        mockMvc.perform(post("/management/health-exam/data/generate-historical")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.generatedCount").value(4));

        verify(dataGenerator).generateHistoricalData(any(), any(), any(), any());
    }

    @Test
    @DisplayName("生成异常结果 - 成功")
    void testGenerateAbnormalResults_Success() throws Exception {
        mockMvc.perform(post("/management/health-exam/data/generate-abnormal/1")
                        .param("condition", "高血压"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("成功生成高血压相关的异常检验结果"));

        verify(dataGenerator).generateAbnormalResultsForCondition(1L, "高血压");
    }

    @Test
    @DisplayName("获取体检数据统计 - 成功")
    void testGetStatistics_Success() throws Exception {
        ExamStatistics stats = new ExamStatistics();
        stats.setTotalExams(1000);
        stats.setTotalLabResults(15000);
        stats.setTotalExamResults(5000);
        stats.setRecentExams(50);

        when(dataGenerator.getStatistics()).thenReturn(stats);

        mockMvc.perform(get("/management/health-exam/data/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.totalExams").value(1000));

        verify(dataGenerator).getStatistics();
    }
}
