package com.health.alert.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * 预警消息生产者
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AlertProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    private static final String ALERT_EVENTS_TOPIC = "alert-events";

    /**
     * 发送预警事件
     */
    public void sendAlertEvent(String eventJson) {
        try {
            kafkaTemplate.send(ALERT_EVENTS_TOPIC, eventJson)
                    .addSuccessCallback(result -> log.debug("预警事件发送成功: offset={}",
                            result.getRecordMetadata().offset()))
                    .addFailureCallback(ex -> log.error("预警事件发送失败", ex));
        } catch (Exception e) {
            log.error("发送预警事件异常", e);
        }
    }

    /**
     * 发送预警状态更新事件
     */
    public void sendAlertStatusUpdate(Long alertId, String status, Long handledBy) {
        String message = String.format(
                "{\"eventType\":\"alert_status_update\",\"alertId\":%d,\"status\":\"%s\",\"handledBy\":%d,\"timestamp\":%d}",
                alertId, status, handledBy, System.currentTimeMillis()
        );
        sendAlertEvent(message);
    }
}
