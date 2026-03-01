package com.health.alert.vo;

import com.health.alert.entity.Alert;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预警VO
 */
@Data
public class AlertVO {

    private Long id;

    private Long patientId;

    private String patientName;

    private Alert.AlertType alertType;

    private String alertTypeName;

    private Alert.AlertSeverity severity;

    private String severityName;

    private Alert.AlertStatus status;

    private String statusName;

    private String title;

    private String description;

    private String healthData;

    private Double currentValue;

    private String referenceRange;

    private Long ruleId;

    private String ruleName;

    private Integer riskLevel;

    private Long handledBy;

    private String handlerName;

    private LocalDateTime handledAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Long handlingCount;

    private LocalDateTime latestHandlingTime;
}
