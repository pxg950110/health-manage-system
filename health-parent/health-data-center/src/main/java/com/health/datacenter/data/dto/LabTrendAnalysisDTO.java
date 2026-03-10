package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 检验趋势分析DTO
 * 分析检验项目的历史变化趋势
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabTrendAnalysisDTO {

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
     * 参考范围
     */
    private String referenceRange;

    /**
     * 当前值
     */
    private String currentValue;

    /**
     * 数值当前值
     */
    private BigDecimal numericCurrentValue;

    /**
     * 上一次值
     */
    private String previousValue;

    /**
     * 数值上一次值
     */
    private BigDecimal numericPreviousValue;

    /**
     * 上一次检验日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate previousTestDate;

    /**
     * 历史平均值
     */
    private BigDecimal historicalAverage;

    /**
     * 历史最小值
     */
    private BigDecimal historicalMin;

    /**
     * 历史最大值
     */
    private BigDecimal historicalMax;

    /**
     * 变化方向（UP-上升, DOWN-下降, STABLE-稳定, FLUCTUATING-波动）
     */
    private String trendDirection;

    /**
     * 变化方向描述
     */
    private String trendDirectionDesc;

    /**
     * 变化百分比
     */
    private BigDecimal changePercent;

    /**
     * 变化描述
     */
    private String changeDescription;

    /**
     * 趋势评估（IMPROVING-改善, WORSENING-恶化, STABLE-稳定）
     */
    private String trendAssessment;

    /**
     * 趋势评估描述
     */
    private String trendAssessmentDesc;

    /**
     * 是否需要关注
     */
    private Boolean needAttention;

    /**
     * 趋势说明
     */
    private String trendExplanation;

    /**
     * 历史数据点数量
     */
    private Integer dataPointCount;

    /**
     * 分析的时间跨度（月）
     */
    private Integer analysisSpanMonths;

    /**
     * 趋势数据点列表
     */
    private List<TrendDataPoint> dataPoints;

    /**
     * 趋势数据点
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendDataPoint {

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
         * 数值结果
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
    }
}
