package com.health.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 健康指标趋势VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "健康指标趋势")
public class MetricTrendVO {

    @Schema(description = "日期")
    private String date;

    @Schema(description = "时间")
    private String time;

    @Schema(description = "指标值")
    private Double value;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "参考最小值")
    private Double referenceMin;

    @Schema(description = "参考最大值")
    private Double referenceMax;

    @Schema(description = "是否异常")
    private Boolean abnormal;
}
