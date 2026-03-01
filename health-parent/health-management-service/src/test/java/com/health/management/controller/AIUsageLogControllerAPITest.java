package com.health.management.controller;

import com.health.management.config.TestConfig;

import com.health.management.entity.AIUsageLog;
import com.health.management.service.AIUsageLogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AIUsageLogController.class)
@ContextConfiguration(classes = TestConfig.class)
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@DisplayName("AI使用日志Controller测试")
class AIUsageLogControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AIUsageLogService logService;

    private List<AIUsageLog> mockLogs;
    private AIUsageLogService.UsageStatistics mockStats;

    @BeforeEach
    void setUp() {
        AIUsageLog log1 = new AIUsageLog();
        log1.setId(1L);
        log1.setUserId(1L);
        log1.setSessionId("session-123");
        log1.setModel("gpt-4");
        log1.setOperation("chat");
        log1.setCreatedAt(LocalDateTime.now());

        AIUsageLog log2 = new AIUsageLog();
        log2.setId(2L);
        log2.setUserId(1L);
        log2.setSessionId("session-123");
        log2.setModel("gpt-4");
        log2.setOperation("embedding");
        log2.setCreatedAt(LocalDateTime.now());

        mockLogs = List.of(log1, log2);

        mockStats = new AIUsageLogService.UsageStatistics();
        mockStats.setTotalCalls(100L);
        mockStats.setSuccessfulCalls(95L);
        mockStats.setFailedCalls(5L);
        mockStats.setTotalTokens(50000L);
    }

    @Test
    @DisplayName("获取用户AI使用日志 - 成功")
    void testGetUserLogs_Success() throws Exception {
        when(logService.getUserLogs(1L)).thenReturn(mockLogs);

        mockMvc.perform(get("/management/ai-usage/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].userId").value(1))
                .andExpect(jsonPath("$.data[0].sessionId").value("session-123"));

        verify(logService).getUserLogs(1L);
    }

    @Test
    @DisplayName("获取会话AI使用日志 - 成功")
    void testGetSessionLogs_Success() throws Exception {
        when(logService.getSessionLogs("session-123")).thenReturn(mockLogs);

        mockMvc.perform(get("/management/ai-usage/session/session-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].sessionId").value("session-123"));

        verify(logService).getSessionLogs("session-123");
    }

    @Test
    @DisplayName("获取AI使用统计 - 成功")
    void testGetStatistics_Success() throws Exception {
        when(logService.getStatistics(null)).thenReturn(mockStats);

        mockMvc.perform(get("/management/ai-usage/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.totalCalls").value(100))
                .andExpect(jsonPath("$.data.successfulCalls").value(95))
                .andExpect(jsonPath("$.data.failedCalls").value(5))
                .andExpect(jsonPath("$.data.totalTokens").value(50000));

        verify(logService).getStatistics(null);
    }

    @Test
    @DisplayName("获取用户AI使用统计 - 成功")
    void testGetStatistics_WithUserId_Success() throws Exception {
        when(logService.getStatistics(1L)).thenReturn(mockStats);

        mockMvc.perform(get("/management/ai-usage/statistics")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.totalCalls").value(100));

        verify(logService).getStatistics(1L);
    }

    @Test
    @DisplayName("获取时间范围内的日志 - 成功")
    void testGetLogsBetween_Success() throws Exception {
        when(logService.getLogsBetween(any(), any())).thenReturn(mockLogs);

        mockMvc.perform(get("/management/ai-usage/range")
                        .param("start", "2024-01-01T00:00:00")
                        .param("end", "2024-12-31T23:59:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());

        verify(logService).getLogsBetween(any(), any());
    }

    @Test
    @DisplayName("获取时间范围内的日志 - 时间格式错误")
    void testGetLogsBetween_InvalidDateFormat() throws Exception {
        mockMvc.perform(get("/management/ai-usage/range")
                        .param("start", "invalid-date")
                        .param("end", "2024-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").notValue(200))
                .andExpect(jsonPath("$.message").value("时间格式错误，请使用ISO格式: yyyy-MM-ddTHH:mm:ss"));
    }

    @Test
    @DisplayName("获取最近的失败记录 - 成功")
    void testGetRecentFailures_Success() throws Exception {
        List<AIUsageLog> failedLogs = mockLogs.subList(0, 1);
        failedLogs.get(0).setSuccess(false);
        failedLogs.get(0).setErrorMessage("Rate limit exceeded");

        when(logService.getRecentFailures()).thenReturn(failedLogs);

        mockMvc.perform(get("/management/ai-usage/failures"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());

        verify(logService).getRecentFailures();
    }

    @Test
    @DisplayName("获取最近的失败记录 - 无失败记录")
    void testGetRecentFailures_Empty() throws Exception {
        when(logService.getRecentFailures()).thenReturn(List.of());

        mockMvc.perform(get("/management/ai-usage/failures"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isEmpty());

        verify(logService).getRecentFailures();
    }
}
