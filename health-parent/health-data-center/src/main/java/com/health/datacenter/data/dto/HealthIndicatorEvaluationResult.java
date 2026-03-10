package com.health.datacenter.data.dto;

import lombok.Data;

/**
 * 健康指标评估结果DTO
 */
@Data
public class HealthIndicatorEvaluationResult {

    /**
     * 指标ID
     */
    private Long indicatorId;

    /**
     * 指标名称
     */
    private String indicatorName;

    /**
     * 指标编码
     */
    private String indicatorCode;

    /**
     * 单位
     */
    private String unit;

    /**
     * 检测值
     */
    private String value;

    /**
     * 状态
     */
    private String status;

    /**
     * 评估信息
     */
    private String message;

    /**
     * 正常范围
     */
    private String normalRange;
}
