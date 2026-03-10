package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 健康数据统计DTO
 * 包含用户健康数据的综合统计信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthStatisticsDTO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 统计时间范围开始
     */
    private LocalDateTime startDate;

    /**
     * 统计时间范围结束
     */
    private LocalDateTime endDate;

    /**
     * 总记录数
     */
    private Integer totalRecords;

    /**
     * 按数据类型分组的统计
     * key: 数据类型 (vital_signs, symptoms, lab_results, medication)
     * value: 该类型的统计信息
     */
    private Map<String, MetricStatisticsDTO> statisticsByType;

    /**
     * 趋势数据
     */
    private List<TrendDataPoint> trendData;

    /**
     * 整体健康评分（0-100）
     */
    private Integer healthScore;

    /**
     * 健康评估摘要
     */
    private String summary;

    /**
     * 异常指标数量
     */
    private Integer abnormalMetricsCount;

    /**
     * 正常指标数量
     */
    private Integer normalMetricsCount;
}
