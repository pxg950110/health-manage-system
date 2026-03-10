package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 趋势数据点DTO
 * 用于表示时间序列数据中的一个点
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrendDataPoint {

    /**
     * 时间点
     */
    private LocalDateTime timestamp;

    /**
     * 数据值
     */
    private BigDecimal value;

    /**
     * 数量（如果适用）
     */
    private Integer count;

    /**
     * 标签/备注
     */
    private String label;
}
