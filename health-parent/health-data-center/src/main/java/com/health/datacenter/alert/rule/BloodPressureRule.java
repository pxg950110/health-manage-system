package com.health.datacenter.alert.rule;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.health.datacenter.alert.entity.Alert;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 血压预警规则
 */
@Component
public class BloodPressureRule implements AlertRuleInterface {
    private static final Logger log = LoggerFactory.getLogger(BloodPressureRule.class);

    // 血压参考值（单位：mmHg）
    private static final double SYSTOLIC_HIGH = 140;      // 收缩压高压
    private static final double SYSTOLIC_LOW = 90;        // 收缩压低压
    private static final double DIASTOLIC_HIGH = 90;      // 舒张压高压
    private static final double DIASTOLIC_LOW = 60;       // 舒张压低压
    private static final double SYSTOLIC_CRITICAL = 180;  // 收缩压危急值
    private static final double DIASTOLIC_CRITICAL = 110; // 舒张压危急值

    @Override
    public boolean matches(Map<String, Object> healthData) {
        if (healthData == null) {
            return false;
        }

        Object systolicObj = healthData.get("systolic");
        Object diastolicObj = healthData.get("diastolic");

        if (systolicObj == null || diastolicObj == null) {
            return false;
        }

        try {
            double systolic = getDoubleValue(systolicObj);
            double diastolic = getDoubleValue(diastolicObj);

            // 检查是否异常
            return isAbnormal(systolic, diastolic);

        } catch (Exception e) {
            log.warn("血压数据解析失败: {}", healthData, e);
            return false;
        }
    }

    @Override
    public Alert.AlertType getAlertType() {
        return Alert.AlertType.BLOOD_PRESSURE;
    }

    @Override
    public Alert.AlertSeverity getSeverity() {
        return Alert.AlertSeverity.MEDIUM;
    }

    @Override
    public String getTitle() {
        return "血压异常预警";
    }

    @Override
    public String getDescription(Map<String, Object> healthData) {
        double systolic = getDoubleValue(healthData.get("systolic"));
        double diastolic = getDoubleValue(healthData.get("diastolic"));

        if (systolic >= SYSTOLIC_CRITICAL || diastolic >= DIASTOLIC_CRITICAL) {
            return "血压危急！收缩压: " + systolic + " mmHg, 舒张压: " + diastolic + " mmHg，请立即就医！";
        } else if (systolic >= SYSTOLIC_HIGH || diastolic >= DIASTOLIC_HIGH) {
            return "血压偏高。收缩压: " + systolic + " mmHg, 舒张压: " + diastolic + " mmHg，建议咨询医生。";
        } else if (systolic <= SYSTOLIC_LOW || diastolic <= DIASTOLIC_LOW) {
            return "血压偏低。收缩压: " + systolic + " mmHg, 舒张压: " + diastolic + " mmHg，建议注意休息。";
        }
        return "血压异常，请关注";
    }

    @Override
    public Object getCurrentValue(Map<String, Object> healthData) {
        double systolic = getDoubleValue(healthData.get("systolic"));
        double diastolic = getDoubleValue(healthData.get("diastolic"));
        return systolic + "/" + diastolic + " mmHg";
    }

    @Override
    public String getReferenceRange() {
        return "收缩压: " + SYSTOLIC_LOW + "-" + SYSTOLIC_HIGH + " mmHg, 舒张压: " + DIASTOLIC_LOW + "-" + DIASTOLIC_HIGH + " mmHg";
    }

    /**
     * 判断血压是否异常
     */
    private boolean isAbnormal(double systolic, double diastolic) {
        return systolic >= SYSTOLIC_HIGH || systolic <= SYSTOLIC_LOW
                || diastolic >= DIASTOLIC_HIGH || diastolic <= DIASTOLIC_LOW;
    }

    /**
     * 获取双精度值
     */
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

    /**
     * 判断是否为危急值
     */
    public boolean isCritical(Map<String, Object> healthData) {
        double systolic = getDoubleValue(healthData.get("systolic"));
        double diastolic = getDoubleValue(healthData.get("diastolic"));
        return systolic >= SYSTOLIC_CRITICAL || diastolic >= DIASTOLIC_CRITICAL;
    }
}
