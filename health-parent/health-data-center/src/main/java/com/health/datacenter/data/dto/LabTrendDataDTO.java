package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 检验项目趋势数据DTO
 * 用于展示检验项目的历史变化趋势
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabTrendDataDTO {

    /**
     * 项目编码
     */
    private String itemCode;

    /**
     * 项目名称
     */
    private String itemName;

    /**
     * 单位
     */
    private String unit;

    /**
     * 参考范围下限
     */
    private BigDecimal referenceMin;

    /**
     * 参考范围上限
     */
    private BigDecimal referenceMax;

    /**
     * 参考范围描述
     */
    private String referenceRange;

    /**
     * 是否定量项目
     */
    private Boolean quantitative;

    /**
     * 趋势数据点列表
     */
    private java.util.List<TrendDataPoint> dataPoints;

    /**
     * 最小值
     */
    private BigDecimal minValue;

    /**
     * 最大值
     */
    private BigDecimal maxValue;

    /**
     * 平均值
     */
    private BigDecimal avgValue;

    /**
     * 最新值
     */
    private BigDecimal latestValue;

    /**
     * 变化趋势（UP-上升, DOWN-下降, STABLE-稳定, FLUCTUATING-波动）
     */
    private String trend;

    /**
     * 趋势描述
     */
    private String trendDescription;

    /**
     * 趋势数据点
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendDataPoint {

        /**
         * 报告ID
         */
        private String reportId;

        /**
         * 报告号
         */
        private String reportNo;

        /**
         * 检验日期
         */
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate testDate;

        /**
         * 结果值
         */
        private String resultValue;

        /**
         * 数值结果（用于趋势计算的数值）
         */
        private BigDecimal numericValue;

        /**
         * 是否异常
         */
        private Boolean isAbnormal;

        /**
         * 异常标识
         */
        private String abnormalFlag;

        /**
         * 异常指示符
         */
        private String abnormalIndicator;

        /**
         * 参考范围
         */
        private String referenceRange;
    }
}
