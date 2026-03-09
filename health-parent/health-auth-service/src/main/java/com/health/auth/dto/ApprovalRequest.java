package com.health.auth.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * 审批请求
 */
@Data
public class ApprovalRequest {
    /**
     * 审批类型（如：PATIENT_INFO_CHANGE, SENSITIVE_DATA_MODIFY）
     */
    @NotBlank(message = "审批类型不能为空")
    @Size(max = 50, message = "审批类型长度不能超过50字符")
    @Pattern(regexp = "^[A-Z_]+$", message = "审批类型只能包含大写字母和下划线")
    private String type;

    /**
     * 目标ID（如：患者ID、记录ID）
     */
    @NotNull(message = "目标ID不能为空")
    @Positive(message = "目标ID必须是正数")
    private Long targetId;

    /**
     * 目标类型（如：PATIENT, HEALTH_RECORD）
     */
    @NotBlank(message = "目标类型不能为空")
    @Size(max = 50, message = "目标类型长度不能超过50字符")
    @Pattern(regexp = "^[A-Z_]+$", message = "目标类型只能包含大写字母和下划线")
    private String targetType;

    /**
     * 申请说明
     */
    @NotBlank(message = "申请说明不能为空")
    @Size(max = 500, message = "申请说明长度不能超过500字符")
    private String comment;
}
