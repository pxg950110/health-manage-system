package com.health.alert.rule;

import com.health.alert.entity.Alert;
import com.health.alert.entity.AlertRule;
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

    private AlertRule testRule;

    @BeforeEach
    void setUp() {
        testRule = new AlertRule();
        testRule.setId(1L);
        testRule.setName("高血压预警规则");
        testRule.setRuleType(Alert.AlertType.BLOOD_PRESSURE);
        testRule.setSeverity(Alert.AlertSeverity.HIGH);
        testRule.setConditions("{\"systolic\": {\"min\": 140}}");
        testRule.setIsActive(true);
        testRule.setPriority(10);
    }

    @Test
    void testBloodPressureRule_MatchesAbnormal() {
        // Given
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("systolic", 150);
        healthData.put("diastolic", 85);

        BloodPressureRule rule = new BloodPressureRule();

        // When
        boolean matches = rule.matches(healthData);

        // Then
        assertThat(matches).isTrue();
        assertThat(rule.getAlertType()).isEqualTo(Alert.AlertType.BLOOD_PRESSURE);
        assertThat(rule.getSeverity()).isEqualTo(Alert.AlertSeverity.MEDIUM);
        assertThat(rule.getTitle()).isEqualTo("血压异常预警");
    }

    @Test
    void testBloodPressureRule_NoMatchNormal() {
        // Given
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("systolic", 120);
        healthData.put("diastolic", 80);

        BloodPressureRule rule = new BloodPressureRule();

        // When
        boolean matches = rule.matches(healthData);

        // Then
        assertThat(matches).isFalse();
    }

    @Test
    void testBloodPressureRule_GetCurrentValue() {
        // Given
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("systolic", 150);
        healthData.put("diastolic", 95);

        BloodPressureRule rule = new BloodPressureRule();

        // When
        Object currentValue = rule.getCurrentValue(healthData);

        // Then
        assertThat(currentValue).isEqualTo("150.0/95.0 mmHg");
    }

    @Test
    void testBloodPressureRule_GetReferenceRange() {
        // Given
        BloodPressureRule rule = new BloodPressureRule();

        // When
        String referenceRange = rule.getReferenceRange();

        // Then
        assertThat(referenceRange).contains("收缩压");
        assertThat(referenceRange).contains("舒张压");
    }

    @Test
    void testBloodPressureRule_IsCritical() {
        // Given
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("systolic", 190);
        healthData.put("diastolic", 120);

        BloodPressureRule rule = new BloodPressureRule();

        // When
        boolean isCritical = rule.isCritical(healthData);

        // Then
        assertThat(isCritical).isTrue();
    }

    @Test
    void testBloodPressureRule_GetDescription() {
        // Given
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("systolic", 150);
        healthData.put("diastolic", 95);

        BloodPressureRule rule = new BloodPressureRule();

        // When
        String description = rule.getDescription(healthData);

        // Then
        assertThat(description).isNotEmpty();
        assertThat(description).contains("血压");
    }
}
