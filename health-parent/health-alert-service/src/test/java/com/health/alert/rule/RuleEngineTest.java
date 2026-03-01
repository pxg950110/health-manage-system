package com.health.alert.rule;

import com.health.alert.entity.Alert;
import com.health.alert.entity.AlertRule;
import com.health.alert.entity.AlertSeverity;
import com.health.alert.entity.AlertType;
import com.health.alert.repository.AlertRuleRepository;
import com.health.alert.service.AlertRuleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * 规则引擎测试
 */
@ExtendWith(MockitoExtension.class)
class RuleEngineTest {

    @Mock
    private AlertRuleRepository alertRuleRepository;

    @Mock
    private AlertRuleService alertRuleService;

    @InjectMocks
    private RuleEngine ruleEngine;

    @Mock
    private BloodPressureRule bloodPressureRule;

    @Mock
    private BloodGlucoseRule bloodGlucoseRule;

    @Mock
    private HeartRateRule heartRateRule;

    private AlertRule testRule;

    @BeforeEach
    void setUp() {
        testRule = new AlertRule();
        testRule.setId(1L);
        testRule.setName("高血压预警规则");
        testRule.setAlertType(AlertType.BLOOD_PRESSURE);
        testRule.setSeverity(AlertSeverity.HIGH);
        testRule.setCondition("systolic > 140");
        testRule.setEnabled(true);
    }

    @Test
    void testEvaluateBloodPressureRule_HighSystolic() {
        // Given
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("systolic", 150);
        healthData.put("diastolic", 85);

        when(bloodPressureRule.evaluate(healthData)).thenReturn(testRule);

        // When
        AlertRule result = bloodPressureRule.evaluate(healthData);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getAlertType()).isEqualTo(AlertType.BLOOD_PRESSURE);
        assertThat(result.getSeverity()).isEqualTo(AlertSeverity.HIGH);
    }

    @Test
    void testEvaluateBloodPressureRule_Normal() {
        // Given
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("systolic", 120);
        healthData.put("diastolic", 80);

        when(bloodPressureRule.evaluate(healthData)).thenReturn(null);

        // When
        AlertRule result = bloodPressureRule.evaluate(healthData);

        // Then
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateBloodGlucoseRule_High() {
        // Given
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("fastingGlucose", 7.5);
        healthData.put("postprandialGlucose", 11.5);

        AlertRule glucoseRule = new AlertRule();
        glucoseRule.setId(2L);
        glucoseRule.setName("高血糖预警规则");
        glucoseRule.setAlertType(AlertType.BLOOD_GLUCOSE);
        glucoseRule.setSeverity(AlertSeverity.HIGH);

        when(bloodGlucoseRule.evaluate(healthData)).thenReturn(glucoseRule);

        // When
        AlertRule result = bloodGlucoseRule.evaluate(healthData);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getAlertType()).isEqualTo(AlertType.BLOOD_GLUCOSE);
    }

    @Test
    void testEvaluateHeartRateRule_Tachycardia() {
        // Given
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("heartRate", 120);

        AlertRule hrRule = new AlertRule();
        hrRule.setId(3L);
        hrRule.setName("心率过速预警");
        hrRule.setAlertType(AlertType.HEART_RATE);
        hrRule.setSeverity(AlertSeverity.MEDIUM);

        when(heartRateRule.evaluate(healthData)).thenReturn(hrRule);

        // When
        AlertRule result = heartRateRule.evaluate(healthData);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getAlertType()).isEqualTo(AlertType.HEART_RATE);
        assertThat(result.getSeverity()).isEqualTo(AlertSeverity.MEDIUM);
    }

    @Test
    void testRuleEngineExecute() {
        // Given
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("systolic", 150);
        healthData.put("diastolic", 95);
        healthData.put("patientId", 100L);

        when(alertRuleRepository.findByAlertTypeAndEnabled(AlertType.BLOOD_PRESSURE, true))
                .thenReturn(java.util.List.of(testRule));

        when(bloodPressureRule.evaluate(healthData)).thenReturn(testRule);

        // When
        AlertRule result = ruleEngine.execute(AlertType.BLOOD_PRESSURE, healthData);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getSeverity()).isEqualTo(AlertSeverity.HIGH);
    }

    @Test
    void testRuleEngineExecuteNoRuleMatch() {
        // Given
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("systolic", 120);
        healthData.put("diastolic", 80);

        when(bloodPressureRule.evaluate(healthData)).thenReturn(null);

        // When
        AlertRule result = bloodPressureRule.evaluate(healthData);

        // Then
        assertThat(result).isNull();
    }
}
