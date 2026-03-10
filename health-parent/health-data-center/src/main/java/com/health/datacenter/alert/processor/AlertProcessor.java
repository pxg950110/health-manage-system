package com.health.datacenter.alert.processor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.datacenter.alert.dto.HealthDataMessage;
import com.health.datacenter.alert.entity.Alert;
import com.health.datacenter.alert.entity.AlertRuleEntity;
import com.health.datacenter.alert.producer.AlertProducer;
import com.health.datacenter.alert.rule.RuleEngine;
import com.health.datacenter.alert.service.AlertRuleService;
import com.health.datacenter.alert.service.AlertService;
import com.health.datacenter.alert.websocket.MessagePusher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 预警处理器
 */
@Component
@RequiredArgsConstructor
public class AlertProcessor {
    private static final Logger log = LoggerFactory.getLogger(AlertProcessor.class);

    private final AlertService alertService;
    private final AlertRuleService ruleService;
    private final RuleEngine ruleEngine;
    private final AlertProducer alertProducer;
    private final MessagePusher messagePusher;
    private final ObjectMapper objectMapper;

    /**
     * 处理健康数据
     */
    public void processHealthData(HealthDataMessage message) {
        try {
            log.info("处理健康数据: patientId={}, dataType={}",
                    message.getPatientId(), message.getDataType());

            // 获取对应类型的规则
            Alert.AlertType alertType = getAlertType(message.getDataType());
            if (alertType == null) {
                log.debug("不支持的预警类型: {}", message.getDataType());
                return;
            }

            // 执行规则引擎
            AlertRuleEntity matchedRule = ruleEngine.execute(alertType, message.getData());

            if (matchedRule != null) {
                // 检查冷却时间
                if (!alertService.canCreateAlert(
                        message.getPatientId(),
                        alertType,
                        matchedRule.getCooldownSeconds() != null ? matchedRule.getCooldownSeconds() : 0)) {
                    log.debug("冷却时间内，跳过创建预警: patientId={}, type={}",
                            message.getPatientId(), alertType);
                    return;
                }

                // 创建预警
                createAlert(message, matchedRule);

                // 发送Kafka通知
                sendAlertEvent(message, matchedRule);

                // WebSocket推送
                pushAlertNotification(message.getPatientId(), matchedRule);
            }

        } catch (Exception e) {
            log.error("处理健康数据失败: patientId={}", message.getPatientId(), e);
        }
    }

    private Alert.AlertType getAlertType(String dataType) {
        if (dataType == null) {
            return null;
        }
        try {
            return Alert.AlertType.valueOf(dataType.toUpperCase());
        } catch (IllegalArgumentException e) {
            // 处理特殊映射
            switch (dataType.toLowerCase()) {
                case "blood_pressure":
                case "血压":
                    return Alert.AlertType.BLOOD_PRESSURE;
                case "blood_glucose":
                case "血糖":
                    return Alert.AlertType.BLOOD_GLUCOSE;
                case "heart_rate":
                case "心率":
                    return Alert.AlertType.HEART_RATE;
                default:
                    return null;
            }
        }
    }

    private void createAlert(HealthDataMessage message, AlertRuleEntity rule) {
        alertService.triggerAlertFromHealthData(
                message.getPatientId(),
                getAlertType(message.getDataType()),
                message.getData(),
                rule.getId()
        );
    }

    @SuppressWarnings("unchecked")
    private void sendAlertEvent(HealthDataMessage message, AlertRuleEntity rule) {
        try {
            Map<String, Object> event = new java.util.HashMap<>();
            event.put("eventType", "alert_triggered");
            event.put("patientId", message.getPatientId());
            event.put("alertType", message.getDataType());
            event.put("ruleId", rule.getId());
            event.put("ruleName", rule.getName());
            event.put("severity", rule.getSeverity().name());
            event.put("timestamp", System.currentTimeMillis());
            alertProducer.sendAlertEvent(objectMapper.writeValueAsString(event));
        } catch (JsonProcessingException e) {
            log.error("发送预警事件失败", e);
        }
    }

    private void pushAlertNotification(Long patientId, AlertRuleEntity rule) {
        String notification = String.format("新预警: %s (%s)",
                rule.getName(), rule.getSeverity());
        messagePusher.pushToPatient(patientId, notification);
    }
}
