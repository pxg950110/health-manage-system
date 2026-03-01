package com.health.alert.dto;

import com.health.alert.entity.Alert;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建预警请求DTO
 */
@Data
public class AlertCreateRequest {

    @NotNull(message = "患者ID不能为空")
    private Long patientId;

    @NotNull(message = "预警类型不能为空")
    private Alert.AlertType alertType;

    @NotNull(message = "严重程度不能为空")
    private Alert.AlertSeverity severity;

    @NotBlank(message = "预警标题不能为空")
    private String title;

    private String description;

    private String healthData;

    private Double currentValue;

    private String referenceRange;

    private Long ruleId;

    private Integer riskLevel;
}
