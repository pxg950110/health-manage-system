package com.health.datacenter.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

/**
 * 数据完成度VO
 */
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

    // Getters and Setters
    public Double getOverallCompletion() {
        return overallCompletion;
    }

    public void setOverallCompletion(Double overallCompletion) {
        this.overallCompletion = overallCompletion;
    }

    public String getQualityLevel() {
        return qualityLevel;
    }

    public void setQualityLevel(String qualityLevel) {
        this.qualityLevel = qualityLevel;
    }

    public Integer getTotalDays() {
        return totalDays;
    }

    public void setTotalDays(Integer totalDays) {
        this.totalDays = totalDays;
    }

    public MetricCompletion getMetricCompletion() {
        return metricCompletion;
    }

    public void setMetricCompletion(MetricCompletion metricCompletion) {
        this.metricCompletion = metricCompletion;
    }

    public RecentRecordStats getRecentStats() {
        return recentStats;
    }

    public void setRecentStats(RecentRecordStats recentStats) {
        this.recentStats = recentStats;
    }

    /**
     * 各指标完成度
     */
    @Schema(description = "各指标完成度")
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

        // Getters and Setters
        public Double getBloodPressure() {
            return bloodPressure;
        }

        public void setBloodPressure(Double bloodPressure) {
            this.bloodPressure = bloodPressure;
        }

        public Double getBloodGlucose() {
            return bloodGlucose;
        }

        public void setBloodGlucose(Double bloodGlucose) {
            this.bloodGlucose = bloodGlucose;
        }

        public Double getHeartRate() {
            return heartRate;
        }

        public void setHeartRate(Double heartRate) {
            this.heartRate = heartRate;
        }

        public Double getWeight() {
            return weight;
        }

        public void setWeight(Double weight) {
            this.weight = weight;
        }

        public Double getMedication() {
            return medication;
        }

        public void setMedication(Double medication) {
            this.medication = medication;
        }

        public Double getSymptom() {
            return symptom;
        }

        public void setSymptom(Double symptom) {
            this.symptom = symptom;
        }
    }

    /**
     * 最近记录统计
     */
    @Schema(description = "最近7天记录情况")
    public static class RecentRecordStats {
        @Schema(description = "最近7天有记录天数")
        private Integer daysWithRecord;

        @Schema(description = "连续记录天数")
        private Integer consecutiveDays;

        @Schema(description = "完成率")
        private Double completionRate;

        @Schema(description = "每日记录情况")
        private Map<String, Boolean> dailyRecord;

        // Getters and Setters
        public Integer getDaysWithRecord() {
            return daysWithRecord;
        }

        public void setDaysWithRecord(Integer daysWithRecord) {
            this.daysWithRecord = daysWithRecord;
        }

        public Integer getConsecutiveDays() {
            return consecutiveDays;
        }

        public void setConsecutiveDays(Integer consecutiveDays) {
            this.consecutiveDays = consecutiveDays;
        }

        public Double getCompletionRate() {
            return completionRate;
        }

        public void setCompletionRate(Double completionRate) {
            this.completionRate = completionRate;
        }

        public Map<String, Boolean> getDailyRecord() {
            return dailyRecord;
        }

        public void setDailyRecord(Map<String, Boolean> dailyRecord) {
            this.dailyRecord = dailyRecord;
        }
    }
}
