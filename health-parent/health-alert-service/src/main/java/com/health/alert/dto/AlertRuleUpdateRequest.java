package com.health.alert.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 更新预警规则请求DTO
 *
 * @author Health System
 */
@Data
public class AlertRuleUpdateRequest {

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

    private Boolean isActive;

    private Integer priority;

    private Integer cooldownSeconds;

    private String notificationChannels;
}
