package com.health.datacenter.data.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 风险评估请求DTO
 */
@Data
public class RiskAssessmentRequest {

    /**
     * 健康记录ID（可选）
     */
    private Long healthRecordId;

    /**
     * 评估数据（JSON格式字符串）
     * 例如: {"age": 45, "gender": "male", "bloodPressure": "140/90", ...}
     */
    @NotBlank(message = "评估数据不能为空")
    private String assessmentData;
}
