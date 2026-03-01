package com.health.alert.dto;

import com.health.alert.entity.Alert;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建预警规则请求DTO
 */
@Data
public class AlertRuleCreateRequest {

    @NotBlank(message = "规则名称不能为空")
    private String name;

    @NotBlank(message = "规则代码不能为空")
    private String ruleCode;

    @NotNull(message = "规则类型不能为空")
    private Alert.AlertType ruleType;

    private String description;

    private String conditions;

    @NotNull(message = "严重程度不能为空")
    private Alert.AlertSeverity severity;

    private Boolean isActive = true;

    private Integer priority;

    private Integer cooldownSeconds;

    private String notificationChannels;
}
