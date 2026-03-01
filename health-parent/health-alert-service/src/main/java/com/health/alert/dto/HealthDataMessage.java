package com.health.alert.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 健康数据消息（来自Kafka）
 */
@Data
public class HealthDataMessage {

    private Long id;

    private Long patientId;

    private String dataType;

    private Map<String, Object> data;

    private LocalDateTime recordedAt;

    private Long deviceId;

    private String source;
}
