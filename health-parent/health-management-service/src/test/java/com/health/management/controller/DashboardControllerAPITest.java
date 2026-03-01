package com.health.management.controller;

import com.health.management.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.management.dto.DashboardDTO;
import com.health.management.service.DashboardService;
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

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DashboardController.class)
@ContextConfiguration(classes = TestConfig.class)
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@DisplayName("仪表盘Controller测试")
class DashboardControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DashboardService dashboardService;

    private DashboardDTO mockDashboard;

    @BeforeEach
    void setUp() {
        mockDashboard = new DashboardDTO();
        DashboardDTO.OverviewStats overviewStats = new DashboardDTO.OverviewStats();
        overviewStats.setTotalPatients(1000L);
        overviewStats.setTodayNewPatients(10L);
        mockDashboard.setOverviewStats(overviewStats);
    }

    @Test
    @DisplayName("获取仪表盘数据 - 成功")
    void testGetDashboardData_Success() throws Exception {
        when(dashboardService.getDashboardData()).thenReturn(mockDashboard);

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("获取成功"))
                .andExpect(jsonPath("$.data.overviewStats.totalPatients").value(1000));

        verify(dashboardService).getDashboardData();
    }

    @Test
    @DisplayName("获取概览统计 - 成功")
    void testGetOverviewStats_Success() throws Exception {
        DashboardDTO.OverviewStats stats = new DashboardDTO.OverviewStats();
        stats.setTotalPatients(1000L);
        stats.setTodayNewPatients(10L);

        when(dashboardService.getOverviewStats()).thenReturn(stats);

        mockMvc.perform(get("/dashboard/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.totalPatients").value(1000));

        verify(dashboardService).getOverviewStats();
    }

    @Test
    @DisplayName("获取患者分布 - 成功")
    void testGetPatientDistribution_Success() throws Exception {
        DashboardDTO.PatientDistribution distribution = new DashboardDTO.PatientDistribution();
        distribution.setStatusDistribution(Map.of("active", 800L, "inactive", 200L));

        when(dashboardService.getPatientDistribution()).thenReturn(distribution);

        mockMvc.perform(get("/dashboard/patient-distribution"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(dashboardService).getPatientDistribution();
    }

    @Test
    @DisplayName("获取慢病统计 - 成功")
    void testGetChronicDiseaseStats_Success() throws Exception {
        List<DashboardDTO.ChronicDiseaseStat> stats = List.of(
                new DashboardDTO.ChronicDiseaseStat(),
                new DashboardDTO.ChronicDiseaseStat()
        );

        when(dashboardService.getChronicDiseaseStats()).thenReturn(stats);

        mockMvc.perform(get("/dashboard/chronic-stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(dashboardService).getChronicDiseaseStats();
    }

    @Test
    @DisplayName("获取待办事项 - 成功")
    void testGetTodoList_Success() throws Exception {
        List<DashboardDTO.TodoItem> todos = List.of(
                new DashboardDTO.TodoItem(),
                new DashboardDTO.TodoItem()
        );

        when(dashboardService.getTodoList()).thenReturn(todos);

        mockMvc.perform(get("/dashboard/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(dashboardService).getTodoList();
    }

    @Test
    @DisplayName("获取健康预警 - 成功")
    void testGetHealthAlerts_Success() throws Exception {
        List<DashboardDTO.HealthAlert> alerts = List.of(
                new DashboardDTO.HealthAlert(),
                new DashboardDTO.HealthAlert()
        );

        when(dashboardService.getHealthAlerts()).thenReturn(alerts);

        mockMvc.perform(get("/dashboard/alerts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(dashboardService).getHealthAlerts();
    }

    @Test
    @DisplayName("获取最近活动 - 成功")
    void testGetRecentActivities_Success() throws Exception {
        List<DashboardDTO.RecentActivity> activities = List.of(
                new DashboardDTO.RecentActivity(),
                new DashboardDTO.RecentActivity()
        );

        when(dashboardService.getRecentActivities(anyInt())).thenReturn(activities);

        mockMvc.perform(get("/dashboard/activities")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(dashboardService).getRecentActivities(10);
    }

    @Test
    @DisplayName("获取最近活动 - 使用默认限制")
    void testGetRecentActivities_WithDefaultLimit() throws Exception {
        when(dashboardService.getRecentActivities(10)).thenReturn(List.of());

        mockMvc.perform(get("/dashboard/activities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(dashboardService).getRecentActivities(10);
    }
}
