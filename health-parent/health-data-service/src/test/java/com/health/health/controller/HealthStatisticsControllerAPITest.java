package com.health.health.controller;

import com.health.health.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.HealthStatisticsDTO;
import com.health.health.dto.MetricStatisticsDTO;
import com.health.health.dto.StatisticsRequest;
import com.health.health.service.HealthStatisticsService;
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
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 健康数据统计控制器API测试
 */
@WebMvcTest(controllers = HealthStatisticsController.class,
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
@DisplayName("健康数据统计控制器测试")
class HealthStatisticsControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private HealthStatisticsService healthStatisticsService;

    private HealthStatisticsDTO mockStatistics;
    private MetricStatisticsDTO mockMetricStatistics;

    @BeforeEach
    void setUp() {
        mockStatistics = new HealthStatisticsDTO();
        mockStatistics.setTotalRecords(100);
        mockStatistics.setHealthScore(85);
        mockStatistics.setAbnormalMetricsCount(5);
        mockStatistics.setNormalMetricsCount(95);

        mockMetricStatistics = new MetricStatisticsDTO();
        mockMetricStatistics.setMetricName("heart_rate");
        mockMetricStatistics.setAverage(new java.math.BigDecimal("75.0"));
        mockMetricStatistics.setMaximum(new java.math.BigDecimal("110.0"));
        mockMetricStatistics.setMinimum(new java.math.BigDecimal("55.0"));
    }

    @Test
    @DisplayName("POST /health-statistics - 获取健康数据统计成功")
    void testGetHealthStatistics_Success() throws Exception {
        // Given
        StatisticsRequest request = StatisticsRequest.builder()
                .startDate(LocalDate.now().minusDays(30).toString())
                .endDate(LocalDate.now().toString())
                .timeGranularity("daily")
                .build();

        when(healthStatisticsService.getHealthStatistics(any(StatisticsRequest.class)))
                .thenReturn(mockStatistics);

        // When & Then
        mockMvc.perform(post("/health-statistics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("获取统计数据成功"))
                .andExpect(jsonPath("$.data.totalRecords").value(100))
                .andExpect(jsonPath("$.data.healthScore").value(85));

        verify(healthStatisticsService).getHealthStatistics(any(StatisticsRequest.class));
    }

    @Test
    @DisplayName("GET /health-statistics/metrics/{dataType} - 获取指标统计成功")
    void testGetMetricStatistics_Success() throws Exception {
        // Given
        when(healthStatisticsService.getMetricStatistics("heart_rate", "avg_value"))
                .thenReturn(mockMetricStatistics);

        // When & Then
        mockMvc.perform(get("/health-statistics/metrics/heart_rate")
                        .param("metricName", "avg_value"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("获取指标统计成功"))
                .andExpect(jsonPath("$.data.metricName").value("heart_rate"))
                .andExpect(jsonPath("$.data.average").value(75.0));

        verify(healthStatisticsService).getMetricStatistics("heart_rate", "avg_value");
    }

    @Test
    @DisplayName("GET /health-statistics/trends/{dataType} - 获取趋势对比数据成功")
    void testGetTrendComparison_Success() throws Exception {
        // Given
        Map<String, Object> comparison = Map.of(
                "current", 75.0,
                "previous", 72.0,
                "change", 3.0,
                "changePercent", 4.17
        );

        when(healthStatisticsService.getTrendComparison("heart_rate", "avg_value", "weekly"))
                .thenReturn(comparison);

        // When & Then
        mockMvc.perform(get("/health-statistics/trends/heart_rate")
                        .param("metricName", "avg_value")
                        .param("granularity", "weekly"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("获取趋势对比成功"))
                .andExpect(jsonPath("$.data.current").value(75.0));

        verify(healthStatisticsService).getTrendComparison("heart_rate", "avg_value", "weekly");
    }

    @Test
    @DisplayName("GET /health-statistics/summary - 获取概要统计成功")
    void testGetSummary_Success() throws Exception {
        // Given
        when(healthStatisticsService.getHealthStatistics(any(StatisticsRequest.class)))
                .thenReturn(mockStatistics);

        // When & Then
        mockMvc.perform(get("/health-statistics/summary")
                        .param("days", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("获取概要成功"))
                .andExpect(jsonPath("$.data.totalRecords").value(100))
                .andExpect(jsonPath("$.data.healthScore").value(85))
                .andExpect(jsonPath("$.data.abnormalMetricsCount").value(5))
                .andExpect(jsonPath("$.data.normalMetricsCount").value(95));

        verify(healthStatisticsService).getHealthStatistics(any(StatisticsRequest.class));
    }
}
