package com.health.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 健康统计VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "健康数据统计")
public class HealthStatisticsVO {

    @Schema(description = "统计周期")
    private String period;

    @Schema(description = "统计开始日期")
    private String startDate;

    @Schema(description = "统计结束日期")
    private String endDate;

    @Schema(description = "平均收缩压")
    private Double avgSystolic;

    @Schema(description = "平均舒张压")
    private Double avgDiastolic;

    @Schema(description = "平均空腹血糖")
    private Double avgFastingGlucose;

    @Schema(description = "平均餐后血糖")
    private Double avgPostprandialGlucose;

    @Schema(description = "平均心率")
    private Double avgHeartRate;

    @Schema(description = "平均体重")
    private Double avgWeight;

    @Schema(description = "血压正常次数")
    private Integer normalBpCount;

    @Schema(description = "血压测量总次数")
    private Integer totalBpCount;

    @Schema(description = "血压达标率")
    private Double bpComplianceRate;

    @Schema(description = "用药依从性")
    private Double medicationCompliance;

    @Schema(description = "数据记录总天数")
    private Integer recordDays;

    @Schema(description = "各指标统计")
    private Map<String, MetricStatistics> metricStats;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class MetricStatistics {
        @Schema(description = "平均值")
        private Double avg;

        @Schema(description = "最大值")
        private Double max;

        @Schema(description = "最小值")
        private Double min;

        @Schema(description = "正常次数")
        private Integer normalCount;

        @Schema(description = "总次数")
        private Integer totalCount;
    }
}
