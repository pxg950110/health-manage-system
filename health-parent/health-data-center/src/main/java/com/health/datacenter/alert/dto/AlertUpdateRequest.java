package com.health.datacenter.alert.dto;

import com.health.datacenter.alert.entity.Alert;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 更新预警请求DTO
 */
public class AlertUpdateRequest {

    @NotNull(message = "预警ID不能为空")
    private Long id;

    private Alert.AlertSeverity severity;

    private String title;

    private String description;

    private Alert.AlertStatus status;

    private Long handledBy;

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Alert.AlertSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(Alert.AlertSeverity severity) {
        this.severity = severity;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Alert.AlertStatus getStatus() {
        return status;
    }

    public void setStatus(Alert.AlertStatus status) {
        this.status = status;
    }

    public Long getHandledBy() {
        return handledBy;
    }

    public void setHandledBy(Long handledBy) {
        this.handledBy = handledBy;
    }
}
