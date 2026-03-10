package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 告警规则DTO
 * 定义健康指标的异常检测规则
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertRuleDTO {

    /**
     * 规则ID
     */
    private Long id;

    /**
     * 用户ID（null表示全局规则）
     */
    private Long userId;

    /**
     * 数据类型
     */
    private String dataType;

    /**
     * 指标名称
     */
    private String metricName;

    /**
     * 规则类型（range, change_rate, pattern）
     */
    private String ruleType;

    /**
     * 最小值
     */
    private BigDecimal minValue;

    /**
     * 最大值
     */
    private BigDecimal maxValue;

    /**
     * 变化率阈值（百分比）
     */
    private BigDecimal changeRateThreshold;

    /**
     * 是否启用
     */
    private Boolean isEnabled;

    /**
     * 严重程度（info, warning, critical）
     */
    private String severity;

    /**
     * 规则描述
     */
    private String description;
}
