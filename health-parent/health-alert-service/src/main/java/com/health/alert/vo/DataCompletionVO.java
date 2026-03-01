package com.health.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 数据完成度VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "健康数据完成度")
public class DataCompletionVO {

    @Schema(description = "总体完成度")
    private Double overallCompletion;

    @Schema(description = "数据质量等级")
    private String qualityLevel;

    @Schema(description = "总记录天数")
    private Integer totalDays;

    @Schema(description = "各指标完成度")
    private MetricCompletion metricCompletion;

    @Schema(description = "最近7天记录情况")
    private RecentRecordStats recentStats;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class MetricCompletion {
        @Schema(description = "血压完成度")
        private Double bloodPressure;

        @Schema(description = "血糖完成度")
        private Double bloodGlucose;

        @Schema(description = "心率完成度")
        private Double heartRate;

        @Schema(description = "体重完成度")
        private Double weight;

        @Schema(description = "用药记录完成度")
        private Double medication;

        @Schema(description = "症状记录完成度")
        private Double symptom;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class RecentRecordStats {
        @Schema(description = "最近7天有记录天数")
        private Integer daysWithRecord;

        @Schema(description = "连续记录天数")
        private Integer consecutiveDays;

        @Schema(description = "完成率")
        private Double completionRate;

        @Schema(description = "每日记录情况")
        private Map<String, Boolean> dailyRecord;
    }
}
