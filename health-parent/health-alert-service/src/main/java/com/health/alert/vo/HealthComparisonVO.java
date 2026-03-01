package com.health.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 健康数据对比VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "健康数据对比")
public class HealthComparisonVO {

    @Schema(description = "对比周期")
    private String comparePeriod;

    @Schema(description = "对比日期范围")
    private String dateRange;

    @Schema(description = "当前周期数据")
    private ComparisonData current;

    @Schema(description = "上期数据")
    private ComparisonData previous;

    @Schema(description = "变化幅度")
    private Map<String, ChangeInfo> changes;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ComparisonData {
        @Schema(description = "平均收缩压")
        private Double avgSystolic;

        @Schema(description = "平均舒张压")
        private Double avgDiastolic;

        @Schema(description = "平均血糖")
        private Double avgGlucose;

        @Schema(description = "平均心率")
        private Double avgHeartRate;

        @Schema(description = "平均体重")
        private Double avgWeight;

        @Schema(description = "用药依从性")
        private Double medicationCompliance;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ChangeInfo {
        @Schema(description = "变化值")
        private Double value;

        @Schema(description = "变化百分比")
        private Double percent;

        @Schema(description = "趋势（up/improve/down/worsen）")
        private String trend;

        @Schema(description = "评价")
        private String evaluation;
    }
}
