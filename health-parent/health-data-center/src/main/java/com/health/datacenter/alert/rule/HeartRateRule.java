package com.health.datacenter.alert.rule;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.health.datacenter.alert.entity.Alert;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 心率预警规则
 */
@Component
public class HeartRateRule implements AlertRuleInterface {
    private static final Logger log = LoggerFactory.getLogger(HeartRateRule.class);

    // 心率参考值（单位：次/分钟）
    private static final int RESTING_HIGH = 100;       // 静息心率高值
    private static final int RESTING_LOW = 60;         // 静息心率低值
    private static final int CRITICAL_HIGH = 120;      // 危急高值
    private static final int CRITICAL_LOW = 40;        // 危急低值

    @Override
    public boolean matches(Map<String, Object> healthData) {
        if (healthData == null) {
            return false;
        }

        Object heartRateObj = healthData.get("heartRate");
        if (heartRateObj == null) {
            return false;
        }

        try {
            int heartRate = getIntValue(heartRateObj);
            return isAbnormal(heartRate);

        } catch (Exception e) {
            log.warn("心率数据解析失败: {}", healthData, e);
            return false;
        }
    }

    @Override
    public Alert.AlertType getAlertType() {
        return Alert.AlertType.HEART_RATE;
    }

    @Override
    public Alert.AlertSeverity getSeverity() {
        return Alert.AlertSeverity.MEDIUM;
    }

    @Override
    public String getTitle() {
        return "心率异常预警";
    }

    @Override
    public String getDescription(Map<String, Object> healthData) {
        int heartRate = getIntValue(healthData.get("heartRate"));

        if (heartRate >= CRITICAL_HIGH) {
            return "心率过快！心率: " + heartRate + " 次/分钟，请立即就医！";
        } else if (heartRate <= CRITICAL_LOW) {
            return "心率过慢！心率: " + heartRate + " 次/分钟，请立即就医！";
        } else if (heartRate >= RESTING_HIGH) {
            return "心率偏快。心率: " + heartRate + " 次/分钟，建议休息观察。";
        } else if (heartRate <= RESTING_LOW) {
            return "心率偏慢。心率: " + heartRate + " 次/分钟，建议咨询医生。";
        }
        return "心率异常，请关注";
    }

    @Override
    public Object getCurrentValue(Map<String, Object> healthData) {
        int heartRate = getIntValue(healthData.get("heartRate"));
        return heartRate + " 次/分钟";
    }

    @Override
    public String getReferenceRange() {
        return "静息心率: 60-100 次/分钟";
    }

    private boolean isAbnormal(int heartRate) {
        return heartRate >= RESTING_HIGH || heartRate <= RESTING_LOW;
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
