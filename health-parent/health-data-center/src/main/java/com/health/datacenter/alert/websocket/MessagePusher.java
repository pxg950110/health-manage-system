package com.health.datacenter.alert.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 消息推送器
 */
@Component
@RequiredArgsConstructor
public class MessagePusher {
    private static final Logger log = LoggerFactory.getLogger(MessagePusher.class);

    private final AlertWebSocketHandler webSocketHandler;

    /**
     * 向指定患者推送消息
     */
    public void pushToPatient(Long patientId, String message) {
        Map<String, Object> notification = Map.of(
                "type", "alert",
                "patientId", patientId,
                "message", message,
                "timestamp", System.currentTimeMillis()
        );
        webSocketHandler.sendToPatient(String.valueOf(patientId), notification);
    }

    /**
     * 推送新预警通知
     */
    public void pushNewAlert(Long patientId, Long alertId, String title, String severity) {
        Map<String, Object> notification = Map.of(
                "type", "new_alert",
                "patientId", patientId,
                "alertId", alertId,
                "title", title,
                "severity", severity,
                "timestamp", System.currentTimeMillis()
        );
        webSocketHandler.sendToPatient(String.valueOf(patientId), notification);
    }

    /**
     * 推送预警状态更新
     */
    public void pushStatusUpdate(Long alertId, String status) {
        Map<String, Object> notification = Map.of(
                "type", "alert_status_update",
                "alertId", alertId,
                "status", status,
                "timestamp", System.currentTimeMillis()
        );
        webSocketHandler.broadcast(notification);
    }

    /**
     * 广播系统消息
     */
    public void broadcastSystemMessage(String message) {
        Map<String, Object> notification = Map.of(
                "type", "system",
                "message", message,
                "timestamp", System.currentTimeMillis()
        );
        webSocketHandler.broadcast(notification);
    }
}
