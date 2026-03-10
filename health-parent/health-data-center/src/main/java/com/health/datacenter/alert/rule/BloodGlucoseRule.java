package com.health.datacenter.alert.rule;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.health.datacenter.alert.entity.Alert;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 血糖预警规则
 */
@Component
public class BloodGlucoseRule implements AlertRuleInterface {
    private static final Logger log = LoggerFactory.getLogger(BloodGlucoseRule.class);

    // 血糖参考值（单位：mmol/L）
    private static final double FASTING_HIGH = 7.0;        // 空腹血糖高值
    private static final double FASTING_LOW = 3.9;         // 空腹血糖低值
    private static final double POSTPRANDIAL_HIGH = 11.1;  // 餐后血糖高值
    private static final double FASTING_CRITICAL = 16.7;   // 空腹血糖危急值
    private static final double HYPOGLYCEMIA = 2.8;        // 低血糖危急值

    @Override
    public boolean matches(Map<String, Object> healthData) {
        if (healthData == null) {
            return false;
        }

        Object glucoseObj = healthData.get("glucose");
        if (glucoseObj == null) {
            return false;
        }

        try {
            double glucose = getDoubleValue(glucoseObj);
            String measureType = getStringValue(healthData.get("measureType"));

            return isAbnormal(glucose, measureType);

        } catch (Exception e) {
            log.warn("血糖数据解析失败: {}", healthData, e);
            return false;
        }
    }

    @Override
    public Alert.AlertType getAlertType() {
        return Alert.AlertType.BLOOD_GLUCOSE;
    }

    @Override
    public Alert.AlertSeverity getSeverity() {
        return Alert.AlertSeverity.MEDIUM;
    }

    @Override
    public String getTitle() {
        return "血糖异常预警";
    }

    @Override
    public String getDescription(Map<String, Object> healthData) {
        double glucose = getDoubleValue(healthData.get("glucose"));
        String measureType = getStringValue(healthData.get("measureType"));
        boolean isFasting = "fasting".equalsIgnoreCase(measureType)
                || "空腹".equals(measureType);

        if (glucose <= HYPOGLYCEMIA) {
            return "严重低血糖！血糖值: " + glucose + " mmol/L，请立即补充糖分！";
        } else if (glucose >= FASTING_CRITICAL) {
            return "血糖过高！血糖值: " + glucose + " mmol/L，请及时就医！";
        } else if (isFasting && glucose >= FASTING_HIGH) {
            return "空腹血糖偏高。血糖值: " + glucose + " mmol/L，建议咨询医生。";
        } else if (!isFasting && glucose >= POSTPRANDIAL_HIGH) {
            return "餐后血糖偏高。血糖值: " + glucose + " mmol/L，建议控制饮食。";
        } else if (glucose <= FASTING_LOW) {
            return "血糖偏低。血糖值: " + glucose + " mmol/L，建议适当补充糖分。";
        }
        return "血糖异常，请关注";
    }

    @Override
    public Object getCurrentValue(Map<String, Object> healthData) {
        double glucose = getDoubleValue(healthData.get("glucose"));
        return glucose + " mmol/L";
    }

    @Override
    public String getReferenceRange() {
        return "空腹: 3.9-7.0 mmol/L, 餐后2小时: <11.1 mmol/L";
    }

    /**
     * 判断血糖是否异常
     */
    private boolean isAbnormal(double glucose, String measureType) {
        boolean isFasting = "fasting".equalsIgnoreCase(measureType)
                || "空腹".equals(measureType);

        if (isFasting) {
            return glucose >= FASTING_HIGH || glucose <= FASTING_LOW;
        } else {
            return glucose >= POSTPRANDIAL_HIGH || glucose <= FASTING_LOW;
        }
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

    private String getStringValue(Object value) {
        return value != null ? value.toString() : "";
    }
}
