package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 指标统计DTO
 * 用于表示单个健康指标的统计信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetricStatisticsDTO {

    /**
     * 指标名称
     */
    private String metricName;

    /**
     * 平均值
     */
    private BigDecimal average;

    /**
     * 最小值
     */
    private BigDecimal minimum;

    /**
     * 最大值
     */
    private BigDecimal maximum;

    /**
     * 最新值
     */
    private BigDecimal latest;

    /**
     * 数据点数量
     */
    private Integer count;

    /**
     * 标准差
     */
    private BigDecimal standardDeviation;

    /**
     * 与上一周期相比的变化百分比
     */
    private BigDecimal changePercentage;

    /**
     * 变化趋势（up, down, stable）
     */
    private String trend;
}
