package com.health.datacenter.alert.dto;

import com.health.datacenter.alert.entity.Alert;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 更新预警规则请求DTO
 *
 * @author Health System
 */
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

    // Getters and Setters

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRuleCode() {
        return ruleCode;
    }

    public void setRuleCode(String ruleCode) {
        this.ruleCode = ruleCode;
    }

    public Alert.AlertType getRuleType() {
        return ruleType;
    }

    public void setRuleType(Alert.AlertType ruleType) {
        this.ruleType = ruleType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getConditions() {
        return conditions;
    }

    public void setConditions(String conditions) {
        this.conditions = conditions;
    }

    public Alert.AlertSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(Alert.AlertSeverity severity) {
        this.severity = severity;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public Integer getCooldownSeconds() {
        return cooldownSeconds;
    }

    public void setCooldownSeconds(Integer cooldownSeconds) {
        this.cooldownSeconds = cooldownSeconds;
    }

    public String getNotificationChannels() {
        return notificationChannels;
    }

    public void setNotificationChannels(String notificationChannels) {
        this.notificationChannels = notificationChannels;
    }
}
