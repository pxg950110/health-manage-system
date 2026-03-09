package com.health.auth.dto;

import lombok.Data;

/**
 * 审批请求
 */
@Data
public class ApprovalRequest {
    /**
     * 审批类型（如：PATIENT_INFO_CHANGE, SENSITIVE_DATA_MODIFY）
     */
    private String type;

    /**
     * 目标ID（如：患者ID、记录ID）
     */
    private Long targetId;

    /**
     * 目标类型（如：PATIENT, HEALTH_RECORD）
     */
    private String targetType;

    /**
     * 申请说明
     */
    private String comment;
}
