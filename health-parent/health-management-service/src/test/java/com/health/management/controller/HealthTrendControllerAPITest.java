package com.health.management.controller;

import com.health.management.config.TestConfig;

import com.health.management.dto.HealthTrendDTO;
import com.health.management.service.HealthTrendService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HealthTrendController.class)
@ContextConfiguration(classes = TestConfig.class)
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@DisplayName("健康趋势图表Controller测试")
class HealthTrendControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HealthTrendService healthTrendService;

    private List<HealthTrendDTO> mockTrendData;

    @BeforeEach
    void setUp() {
        HealthTrendDTO dto1 = new HealthTrendDTO();
        dto1.setDate("2024-01-01");
        dto1.setValue("120");

        HealthTrendDTO dto2 = new HealthTrendDTO();
        dto2.setDate("2024-01-02");
        dto2.setValue("118");

        mockTrendData = List.of(dto1, dto2);
    }

    @Test
    @DisplayName("获取血压趋势数据 - 成功")
    void testGetBloodPressureTrend_Success() throws Exception {
        when(healthTrendService.getBloodPressureTrend(eq("PATIENT001"), any())).thenReturn(mockTrendData);

        mockMvc.perform(get("/api/health/trend/blood-pressure/PATIENT001")
                        .param("days", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].date").value("2024-01-01"));

        verify(healthTrendService).getBloodPressureTrend(eq("PATIENT001"), eq(7));
    }

    @Test
    @DisplayName("获取血压趋势数据 - 使用默认天数")
    void testGetBloodPressureTrend_WithDefaultDays() throws Exception {
        when(healthTrendService.getBloodPressureTrend(eq("PATIENT001"), eq(7))).thenReturn(mockTrendData);

        mockMvc.perform(get("/api/health/trend/blood-pressure/PATIENT001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(healthTrendService).getBloodPressureTrend(eq("PATIENT001"), eq(7));
    }

    @Test
    @DisplayName("获取血糖趋势数据 - 成功")
    void testGetBloodSugarTrend_Success() throws Exception {
        when(healthTrendService.getBloodSugarTrend(eq("PATIENT001"), any())).thenReturn(mockTrendData);

        mockMvc.perform(get("/api/health/trend/blood-sugar/PATIENT001")
                        .param("days", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(healthTrendService).getBloodSugarTrend(eq("PATIENT001"), eq(7));
    }

    @Test
    @DisplayName("获取血糖趋势数据 - 使用默认天数")
    void testGetBloodSugarTrend_WithDefaultDays() throws Exception {
        when(healthTrendService.getBloodSugarTrend(eq("PATIENT001"), eq(7))).thenReturn(mockTrendData);

        mockMvc.perform(get("/api/health/trend/blood-sugar/PATIENT001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(healthTrendService).getBloodSugarTrend(eq("PATIENT001"), eq(7));
    }

    @Test
    @DisplayName("获取心率趋势数据 - 成功")
    void testGetHeartRateTrend_Success() throws Exception {
        when(healthTrendService.getHeartRateTrend(eq("PATIENT001"), any())).thenReturn(mockTrendData);

        mockMvc.perform(get("/api/health/trend/heart-rate/PATIENT001")
                        .param("days", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(healthTrendService).getHeartRateTrend(eq("PATIENT001"), eq(7));
    }

    @Test
    @DisplayName("获取心率趋势数据 - 使用默认天数")
    void testGetHeartRateTrend_WithDefaultDays() throws Exception {
        when(healthTrendService.getHeartRateTrend(eq("PATIENT001"), eq(7))).thenReturn(mockTrendData);

        mockMvc.perform(get("/api/health/trend/heart-rate/PATIENT001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(healthTrendService).getHeartRateTrend(eq("PATIENT001"), eq(7));
    }

    @Test
    @DisplayName("获取体重趋势数据 - 成功")
    void testGetWeightTrend_Success() throws Exception {
        when(healthTrendService.getWeightTrend(eq("PATIENT001"), any())).thenReturn(mockTrendData);

        mockMvc.perform(get("/api/health/trend/weight/PATIENT001")
                        .param("days", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(healthTrendService).getWeightTrend(eq("PATIENT001"), eq(30));
    }

    @Test
    @DisplayName("获取体重趋势数据 - 使用默认天数")
    void testGetWeightTrend_WithDefaultDays() throws Exception {
        when(healthTrendService.getWeightTrend(eq("PATIENT001"), eq(30))).thenReturn(mockTrendData);

        mockMvc.perform(get("/api/health/trend/weight/PATIENT001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(healthTrendService).getWeightTrend(eq("PATIENT001"), eq(30));
    }

    @Test
    @DisplayName("获取健康数据统计 - 成功")
    void testGetHealthStatistics_Success() throws Exception {
        Map<String, Object> stats = Map.of(
                "avgBloodPressure", "120/80",
                "avgBloodSugar", "5.5",
                "avgHeartRate", 75
        );

        when(healthTrendService.getHealthStatistics(eq("PATIENT001"), any())).thenReturn(stats);

        mockMvc.perform(get("/api/health/trend/statistics/PATIENT001")
                        .param("days", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.avgBloodPressure").value("120/80"))
                .andExpect(jsonPath("$.data.avgHeartRate").value(75));

        verify(healthTrendService).getHealthStatistics(eq("PATIENT001"), eq(30));
    }

    @Test
    @DisplayName("获取健康数据统计 - 使用默认天数")
    void testGetHealthStatistics_WithDefaultDays() throws Exception {
        when(healthTrendService.getHealthStatistics(eq("PATIENT001"), eq(30))).thenReturn(Map.of());

        mockMvc.perform(get("/api/health/trend/statistics/PATIENT001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(healthTrendService).getHealthStatistics(eq("PATIENT001"), eq(30));
    }
}
