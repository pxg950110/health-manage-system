package com.health.datacenter.alert.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * 预警消息生产者
 */
@Component
@RequiredArgsConstructor
public class AlertProducer {
    private static final Logger log = LoggerFactory.getLogger(AlertProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;

    private static final String ALERT_EVENTS_TOPIC = "alert-events";

    /**
     * 发送预警事件
     */
    public void sendAlertEvent(String eventJson) {
        try {
            kafkaTemplate.send(ALERT_EVENTS_TOPIC, eventJson);
            log.debug("预警事件已发送: {}", eventJson);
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
