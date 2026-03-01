package com.health.alert.vo;

import com.health.alert.entity.Alert;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预警规则VO
 */
@Data
public class AlertRuleVO {

    private Long id;

    private String name;

    private String ruleCode;

    private Alert.AlertType ruleType;

    private String ruleTypeName;

    private String description;

    private String conditions;

    private Alert.AlertSeverity severity;

    private String severityName;

    private Boolean isActive;

    private Integer priority;

    private Integer cooldownSeconds;

    private String notificationChannels;

    private Long createdBy;

    private String createdByName;

    private Long updatedBy;

    private String updatedByName;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Long alertCount;
}
