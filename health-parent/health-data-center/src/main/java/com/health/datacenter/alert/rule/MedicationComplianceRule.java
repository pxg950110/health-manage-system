package com.health.datacenter.alert.rule;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.health.datacenter.alert.entity.Alert;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 用药依从性预警规则
 */
@Component
public class MedicationComplianceRule implements AlertRuleInterface {
    private static final Logger log = LoggerFactory.getLogger(MedicationComplianceRule.class);

    // 依从性阈值
    private static final double COMPLIANCE_THRESHOLD = 0.8;  // 80%
    private static final double WARNING_THRESHOLD = 0.6;     // 60%

    @Override
    public boolean matches(Map<String, Object> healthData) {
        if (healthData == null) {
            return false;
        }

        Object complianceObj = healthData.get("compliance");
        if (complianceObj == null) {
            return false;
        }

        try {
            double compliance = getDoubleValue(complianceObj);
            return compliance < COMPLIANCE_THRESHOLD;

        } catch (Exception e) {
            log.warn("依从性数据解析失败: {}", healthData, e);
            return false;
        }
    }

    @Override
    public Alert.AlertType getAlertType() {
        return Alert.AlertType.COMPLIANCE;
    }

    @Override
    public Alert.AlertSeverity getSeverity() {
        return Alert.AlertSeverity.LOW;
    }

    @Override
    public String getTitle() {
        return "用药依从性预警";
    }

    @Override
    public String getDescription(Map<String, Object> healthData) {
        double compliance = getDoubleValue(healthData.get("compliance"));
        int missedDoses = getIntValue(healthData.get("missedDoses"));

        if (compliance < WARNING_THRESHOLD) {
            return "用药依从性严重不足！本周已漏服 " + missedDoses + " 次，请按时服药。";
        } else {
            return "用药依从性偏低。本周已漏服 " + missedDoses + " 次，建议提高依从性。";
        }
    }

    @Override
    public Object getCurrentValue(Map<String, Object> healthData) {
        double compliance = getDoubleValue(healthData.get("compliance"));
        return (int) (compliance * 100) + "%";
    }

    @Override
    public String getReferenceRange() {
        return "建议保持在80%以上";
    }

    private double getDoubleValue(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (Exception e) {
            return 0;
        }
    }

    private int getIntValue(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (Exception e) {
            return 0;
        }
    }
}
