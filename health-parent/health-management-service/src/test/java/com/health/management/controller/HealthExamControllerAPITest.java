package com.health.management.controller;

import com.health.management.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.management.dto.HealthExamDetailDTO;
import com.health.management.dto.HealthExamListDTO;
import com.health.management.service.HealthExamService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HealthExamController.class)
@ContextConfiguration(classes = TestConfig.class)
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@DisplayName("体检管理Controller测试")
class HealthExamControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private HealthExamService healthExamService;

    private HealthExamDetailDTO mockDetail;
    private HealthExamListDTO mockListItem;

    @BeforeEach
    void setUp() {
        mockDetail = new HealthExamDetailDTO();
        mockDetail.setId(1L);
        mockDetail.setExamNo("EXAM001");
        mockDetail.setExamDate(LocalDate.now());

        mockListItem = new HealthExamListDTO();
        mockListItem.setId(1L);
        mockListItem.setExamNo("EXAM001");
        mockListItem.setExamDate(LocalDate.now());
    }

    @Test
    @DisplayName("获取体检列表 - 成功")
    void testGetExamList_Success() throws Exception {
        when(healthExamService.getExamList(any(), any(), any(), any(), any(), any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(get("/api/management/health-exams")
                        .param("page", "1")
                        .param("size", "20"))"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").exists())
                .andExpect(jsonPath("$.list").exists());

        verify(healthExamService).getExamList(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("获取体检列表 - 带患者ID过滤")
    void testGetExamList_WithPatientId_Success() throws Exception {
        when(healthExamService.getExamList(any(), any(), any(), any(), any(), any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(get("/api/management/health-exams")
                        .param("patientId", "1")
                        .param("page", "1")
                        .param("size", "20"))"))))
                .andExpect(status().isOk());

        verify(healthExamService).getExamList(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("获取体检列表 - 带日期范围过滤")
    void testGetExamList_WithDateRange_Success() throws Exception {
        when(healthExamService.getExamList(any(), any(), any(), any(), any(), any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(get("/api/management/health-exams")
                        .param("startDate", "2024-01-01")
                        .param("endDate", "2024-12-31")
                        .param("page", "1")
                        .param("size", "20"))"))))
                .andExpect(status().isOk());

        verify(healthExamService).getExamList(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("获取体检详情 - 成功")
    void testGetExamDetail_Success() throws Exception {
        when(healthExamService.getExamDetail(1L)).thenReturn(mockDetail);

        mockMvc.perform(get("/api/management/health-exams/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.examNo").value("EXAM001"));

        verify(healthExamService).getExamDetail(1L);
    }

    @Test
    @DisplayName("获取患者最新体检 - 成功")
    void testGetLatestExam_Success() throws Exception {
        when(healthExamService.getLatestExam(1L)).thenReturn(mockDetail);

        mockMvc.perform(get("/api/management/health-exams/latest")
                        .param("patientId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(healthExamService).getLatestExam(1L);
    }

    @Test
    @DisplayName("获取患者最新体检 - 无数据")
    void testGetLatestExam_NoContent() throws Exception {
        when(healthExamService.getLatestExam(1L)).thenReturn(null);

        mockMvc.perform(get("/api/management/health-exams/latest")
                        .param("patientId", "1"))
                .andExpect(status().isNoContent());

        verify(healthExamService).getLatestExam(1L);
    }

    @Test
    @DisplayName("获取体检统计 - 成功")
    void testGetStatistics_Success() throws Exception {
        HealthExamService.ExamStatistics stats = new HealthExamService.ExamStatistics();
        stats.setTotalCount(10);
        stats.setAverageScore(new java.math.BigDecimal("80.5"));

        when(healthExamService.getExamStatistics(1L)).thenReturn(stats);

        mockMvc.perform(get("/api/management/health-exams/statistics")
                        .param("patientId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").value(10))
                .andExpect(jsonPath("$.averageScore").value(80.5));

        verify(healthExamService).getExamStatistics(1L);
    }
}
