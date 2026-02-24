package com.health.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.*;
import com.health.health.entity.HealthRecord;
import com.health.health.repository.HealthRecordMapper;
import com.health.health.common.context.UserContext;
import com.health.health.common.exception.BusinessException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 健康数据统计服务单元测试
 * 测试健康数据的统计、趋势分析等功能
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("健康数据统计服务测试")
class HealthStatisticsServiceTest {

    @Mock
    private HealthRecordMapper healthRecordMapper;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private HealthStatisticsService healthStatisticsService;

    private MockedStatic<UserContext> userContextMock;

    private static final Long TEST_USER_ID = 1L;
    private static final String TEST_DATA_TYPE = "vital_signs";

    @BeforeEach
    void setUp() {
        userContextMock = mockStatic(UserContext.class);
        userContextMock.when(UserContext::getUserId).thenReturn(TEST_USER_ID);
    }

    @AfterEach
    void tearDown() {
        if (userContextMock != null) {
            userContextMock.close();
        }
    }

    @Test
    @DisplayName("获取健康统计 - 成功（有数据）")
    void getHealthStatistics_Success_WithData() {
        // Given
        List<HealthRecord> records = createTestRecords();
        lenient().when(healthRecordMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(records);

        StatisticsRequest request = StatisticsRequest.builder()
                .timeGranularity("daily")
                .includeTrends(false)
                .build();

        // When
        HealthStatisticsDTO statistics = healthStatisticsService.getHealthStatistics(request);

        // Then
        assertThat(statistics).isNotNull();
        assertThat(statistics.getUserId()).isEqualTo(TEST_USER_ID);
        assertThat(statistics.getTotalRecords()).isEqualTo(records.size());
        assertThat(statistics.getHealthScore()).isGreaterThan(0);
        verify(healthRecordMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("获取健康统计 - 无数据")
    void getHealthStatistics_NoData() {
        // Given
        when(healthRecordMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        StatisticsRequest request = StatisticsRequest.builder()
                .timeGranularity("daily")
                .build();

        // When
        HealthStatisticsDTO statistics = healthStatisticsService.getHealthStatistics(request);

        // Then
        assertThat(statistics).isNotNull();
        assertThat(statistics.getTotalRecords()).isEqualTo(0);
        assertThat(statistics.getHealthScore()).isEqualTo(0);
        assertThat(statistics.getSummary()).isEqualTo("暂无数据");
    }

    @Test
    @DisplayName("获取健康统计 - 用户未登录")
    void getHealthStatistics_UserNotLoggedIn() {
        // Given
        userContextMock.when(UserContext::getUserId).thenReturn(null);

        StatisticsRequest request = StatisticsRequest.builder()
                .timeGranularity("daily")
                .build();

        // When & Then
        assertThatThrownBy(() -> healthStatisticsService.getHealthStatistics(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户未登录");

        verify(healthRecordMapper, never()).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("获取指标统计 - 成功")
    void getMetricStatistics_Success() {
        // Given
        List<HealthRecord> records = createTestRecords();
        lenient().when(healthRecordMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(records);

        // When
        MetricStatisticsDTO statistics = healthStatisticsService.getMetricStatistics(TEST_DATA_TYPE, "heartRate");

        // Then
        assertThat(statistics).isNotNull();
        assertThat(statistics.getMetricName()).isEqualTo("heartRate");
        verify(healthRecordMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("获取趋势对比 - 成功")
    void getTrendComparison_Success() {
        // Given
        List<HealthRecord> currentRecords = createTestRecords();
        List<HealthRecord> previousRecords = createTestRecords();

        lenient().when(healthRecordMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(currentRecords)
                .thenReturn(previousRecords);

        // When
        var comparison = healthStatisticsService.getTrendComparison(TEST_DATA_TYPE, "heartRate", "weekly");

        // Then
        assertThat(comparison).isNotNull();
        assertThat(comparison).containsKey("currentPeriod");
        assertThat(comparison).containsKey("previousPeriod");
        verify(healthRecordMapper, times(2)).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("获取趋势对比 - 用户未登录")
    void getTrendComparison_UserNotLoggedIn() {
        // Given
        userContextMock.when(UserContext::getUserId).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> healthStatisticsService.getTrendComparison(TEST_DATA_TYPE, "heartRate", "weekly"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户未登录");

        verify(healthRecordMapper, never()).selectList(any(LambdaQueryWrapper.class));
    }

    /**
     * 创建测试健康记录
     */
    private List<HealthRecord> createTestRecords() {
        List<HealthRecord> records = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            HealthRecord record = new HealthRecord();
            record.setId((long) (i + 1));
            record.setUserId(TEST_USER_ID);
            record.setDataType(TEST_DATA_TYPE);
            record.setData("{\"heartRate\":72,\"bloodPressure\":{\"systolic\":120,\"diastolic\":80}}");
            record.setSource("manual");
            record.setAiAnalyzed(0);
            record.setRecordedAt(LocalDateTime.now().minusDays(i));
            records.add(record);
        }

        return records;
    }
}
