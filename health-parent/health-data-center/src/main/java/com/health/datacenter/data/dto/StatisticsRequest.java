package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 统计查询请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsRequest {

    /**
     * 开始日期
     */
    private String startDate;

    /**
     * 结束日期
     */
    private String endDate;

    /**
     * 数据类型（可选，用于筛选特定类型的数据）
     */
    private String dataType;

    /**
     * 时间粒度（daily, weekly, monthly）
     */
    @NotBlank(message = "时间粒度不能为空")
    private String timeGranularity;

    /**
     * 是否包含趋势数据
     */
    private Boolean includeTrends;

    /**
     * 是否与上一周期对比
     */
    private Boolean compareWithPrevious;

    /**
     * 限制返回的数据点数量
     */
    private Integer limit;
}
