package com.health.alert.dto;

import com.health.alert.entity.AlertHandling;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预警处理请求DTO
 */
@Data
public class AlertHandlingRequest {

    @NotNull(message = "预警ID不能为空")
    private Long alertId;

    @NotNull(message = "处理类型不能为空")
    private AlertHandling.HandlingType handlingType;

    @NotBlank(message = "处理内容不能为空")
    private String handlingContent;

    private String resultNotes;

    private Boolean isPatientContacted;

    private String patientResponse;

    private LocalDateTime nextFollowUp;
}
