package com.health.alert.dto;

import com.health.alert.entity.Alert;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 更新预警请求DTO
 */
@Data
public class AlertUpdateRequest {

    @NotNull(message = "预警ID不能为空")
    private Long id;

    private Alert.AlertSeverity severity;

    private String title;

    private String description;

    private Alert.AlertStatus status;

    private Long handledBy;
}
