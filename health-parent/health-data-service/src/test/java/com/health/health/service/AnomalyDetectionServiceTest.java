package com.health.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.AlertRuleDTO;
import com.health.health.dto.AlertPreferenceDTO;
import com.health.health.dto.AnomalyAlertDTO;
import com.health.health.entity.AlertRule;
import com.health.health.entity.AlertPreference;
import com.health.health.entity.AnomalyAlert;
import com.health.health.entity.HealthRecord;
import com.health.health.repository.AlertRuleMapper;
import com.health.health.repository.AlertPreferenceMapper;
import com.health.health.repository.AnomalyAlertMapper;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * 异常检测服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("异常检测服务测试")
class AnomalyDetectionServiceTest {

    @Mock
    private HealthRecordMapper healthRecordMapper;

    @Mock
    private AnomalyAlertMapper anomalyAlertMapper;

    @Mock
    private AlertRuleMapper alertRuleMapper;

    @Mock
    private AlertPreferenceMapper alertPreferenceMapper;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private AnomalyDetectionService anomalyDetectionService;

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
    @DisplayName("检测异常 - 成功（值超出范围）")
    void detectAnomalies_Success_ValueOutOfRange() {
        // Given
        HealthRecord record = createHealthRecord();
        lenient().when(alertPreferenceMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());
        lenient().when(alertRuleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(createTestAlertRules());

        // When
        anomalyDetectionService.detectAnomalies(record);

        // Then
        verify(anomalyAlertMapper, times(1)).insert(any(AnomalyAlert.class));
    }

    @Test
    @DisplayName("检测异常 - 用户未登录")
    void detectAnomalies_UserNotLoggedIn() {
        // Given
        userContextMock.when(UserContext::getUserId).thenReturn(null);

        HealthRecord record = createHealthRecord();

        // When & Then
        anomalyDetectionService.detectAnomalies(record);

        // Then - should not crash, just log warning and return
        verify(anomalyAlertMapper, never()).insert(any(AnomalyAlert.class));
    }

    @Test
    @DisplayName("标记告警为已读 - 成功")
    void markAlertAsRead_Success() {
        // Given
        Long alertId = 1L;
        AnomalyAlert alert = new AnomalyAlert();
        alert.setId(alertId);
        alert.setUserId(TEST_USER_ID);
        alert.setIsRead(false);

        lenient().when(anomalyAlertMapper.selectById(alertId)).thenReturn(alert);

        // When
        anomalyDetectionService.markAlertAsRead(alertId);

        // Then
        verify(anomalyAlertMapper, times(1)).updateById(any(AnomalyAlert.class));
        verify(anomalyAlertMapper, times(1)).selectById(alertId);
    }

    @Test
    @DisplayName("标记告警为已读 - 用户未登录")
    void markAlertAsRead_UserNotLoggedIn() {
        // Given
        userContextMock.when(UserContext::getUserId).thenReturn(null);
        Long alertId = 1L;

        // When & Then
        assertThatThrownBy(() -> anomalyDetectionService.markAlertAsRead(alertId))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户未登录");
    }

    @Test
    @DisplayName("标记告警为已解决 - 成功")
    void markAlertAsResolved_Success() {
        // Given
        Long alertId = 1L;
        AnomalyAlert alert = new AnomalyAlert();
        alert.setId(alertId);
        alert.setUserId(TEST_USER_ID);
        alert.setIsResolved(false);

        lenient().when(anomalyAlertMapper.selectById(alertId)).thenReturn(alert);

        // When
        anomalyDetectionService.markAlertAsResolved(alertId);

        // Then
        verify(anomalyAlertMapper, times(1)).updateById(any(AnomalyAlert.class));
        verify(anomalyAlertMapper, times(1)).selectById(alertId);
    }

    @Test
    @DisplayName("创建告警规则 - 成功")
    void createAlertRule_Success() {
        // Given
        AlertRuleDTO request = createAlertRuleRequest();

        // When
        anomalyDetectionService.createAlertRule(request);

        // Then
        verify(alertRuleMapper, times(1)).insert(any(AlertRule.class));
    }

    @Test
    @DisplayName("获取用户告警规则 - 成功")
    void getUserAlertRules_Success() {
        // Given
        List<AlertRule> rules = createTestAlertRules();
        lenient().when(alertRuleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(rules);

        // When
        List<AlertRuleDTO> result = anomalyDetectionService.getUserAlertRules();

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(rules.size());
    }

    @Test
    @DisplayName("设置告警偏好 - 成功")
    void setAlertPreferences_Success() {
        // Given
        AlertPreferenceDTO request = createAlertPreferenceRequest();

        // When
        anomalyDetectionService.setAlertPreferences(request);

        // Then
        verify(alertPreferenceMapper, times(1)).delete(any());
        verify(alertPreferenceMapper, times(1)).insert(any(AlertPreference.class));
    }

    @Test
    @DisplayName("获取告警偏好 - 成功（无自定义）")
    void getAlertPreferences_Success_NoCustom() {
        // Given
        lenient().when(alertPreferenceMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        // When
        AlertPreferenceDTO result = anomalyDetectionService.getAlertPreferences();

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getEmailEnabled()).isTrue();
        assertThat(result.getSmsEnabled()).isFalse();
        assertThat(result.getPushEnabled()).isTrue();
    }

    @Test
    @DisplayName("获取告警偏好 - 成功（有自定义）")
    void getAlertPreferences_Success_WithCustom() {
        // Given
        List<AlertPreference> preferences = new ArrayList<>();
        AlertPreference pref = new AlertPreference();
        pref.setUserId(TEST_USER_ID);
        pref.setEmailEnabled(false);
        pref.setSmsEnabled(true);
        pref.setPushEnabled(true);
        preferences.add(pref);

        lenient().when(alertPreferenceMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(preferences);

        // When
        AlertPreferenceDTO result = anomalyDetectionService.getAlertPreferences();

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getEmailEnabled()).isFalse();
        assertThat(result.getSmsEnabled()).isTrue();
    }

    @Test
    @DisplayName("根据记录ID检测异常 - 成功")
    void detectAnomaliesByRecordId_Success() {
        // Given
        Long recordId = 1L;
        HealthRecord record = createHealthRecord();
        record.setId(recordId);

        lenient().when(healthRecordMapper.selectById(recordId)).thenReturn(record);
        lenient().when(alertPreferenceMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());
        lenient().when(alertRuleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(createTestAlertRules());

        // When
        anomalyDetectionService.detectAnomaliesByRecordId(recordId);

        // Then
        verify(anomalyAlertMapper, times(1)).insert(any(AnomalyAlert.class));
    }

    @Test
    @DisplayName("根据记录ID检测异常 - 记录不存在")
    void detectAnomaliesByRecordId_RecordNotFound() {
        // Given
        Long recordId = 1L;
        lenient().when(healthRecordMapper.selectById(recordId)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> anomalyDetectionService.detectAnomaliesByRecordId(recordId))
                .isInstanceOf(BusinessException.class)
                .hasMessage("健康记录不存在");
    }

    /**
     * 创建测试健康记录
     */
    private HealthRecord createHealthRecord() {
        HealthRecord record = new HealthRecord();
        record.setId(1L);
        record.setUserId(TEST_USER_ID);
        record.setDataType(TEST_DATA_TYPE);
        record.setData("{\"heartRate\":150,\"bloodPressure\":{\"systolic\":180,\"diastolic\":120}}");
        record.setSource("manual");
        record.setAiAnalyzed(0);
        record.setRecordedAt(LocalDateTime.now());
        return record;
    }

    /**
     * 创建测试告警规则
     */
    private List<AlertRule> createTestAlertRules() {
        List<AlertRule> rules = new ArrayList<>();

        AlertRule rule1 = new AlertRule();
        rule1.setId(1L);
        rule1.setUserId(TEST_USER_ID);
        rule1.setDataType(TEST_DATA_TYPE);
        rule1.setMetricName("heartRate");
        rule1.setRuleType("range");
        rule1.setMinValue("40");
        rule1.setMaxValue("120");
        rule1.setIsEnabled(true);
        rule1.setSeverity("warning");
        rule1.setDescription("心率正常范围");
        rules.add(rule1);

        AlertRule rule2 = new AlertRule();
        rule2.setId(2L);
        rule2.setUserId(TEST_USER_ID);
        rule2.setDataType(TEST_DATA_TYPE);
        rule2.setMetricName("heartRate");
        rule2.setRuleType("range");
        rule2.setMinValue("120");
        rule2.setMaxValue("180");
        rule2.setIsEnabled(true);
        rule2.setSeverity("critical");
        rule2.setDescription("心率异常范围");
        rules.add(rule2);

        return rules;
    }

    /**
     * 创建告警规则请求
     */
    private AlertRuleDTO createAlertRuleRequest() {
        return AlertRuleDTO.builder()
                .dataType(TEST_DATA_TYPE)
                .metricName("heartRate")
                .ruleType("range")
                .minValue(new BigDecimal("60"))
                .maxValue(new BigDecimal("100"))
                .changeRateThreshold(new BigDecimal("50"))
                .severity("warning")
                .description("Test rule")
                .build();
    }

    /**
     * 创建告警偏好请求
     */
    private AlertPreferenceDTO createAlertPreferenceRequest() {
        return AlertPreferenceDTO.builder()
                .emailEnabled(true)
                .smsEnabled(false)
                .pushEnabled(true)
                .frequency("daily")
                .quietHoursStart("22:00:00")
                .quietHoursEnd("08:00:00")
                .build();
    }
}
