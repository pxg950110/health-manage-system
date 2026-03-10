package com.health.datacenter.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

/**
 * 健康统计VO
 */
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

    // Getters and Setters
    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public Double getAvgSystolic() {
        return avgSystolic;
    }

    public void setAvgSystolic(Double avgSystolic) {
        this.avgSystolic = avgSystolic;
    }

    public Double getAvgDiastolic() {
        return avgDiastolic;
    }

    public void setAvgDiastolic(Double avgDiastolic) {
        this.avgDiastolic = avgDiastolic;
    }

    public Double getAvgFastingGlucose() {
        return avgFastingGlucose;
    }

    public void setAvgFastingGlucose(Double avgFastingGlucose) {
        this.avgFastingGlucose = avgFastingGlucose;
    }

    public Double getAvgPostprandialGlucose() {
        return avgPostprandialGlucose;
    }

    public void setAvgPostprandialGlucose(Double avgPostprandialGlucose) {
        this.avgPostprandialGlucose = avgPostprandialGlucose;
    }

    public Double getAvgHeartRate() {
        return avgHeartRate;
    }

    public void setAvgHeartRate(Double avgHeartRate) {
        this.avgHeartRate = avgHeartRate;
    }

    public Double getAvgWeight() {
        return avgWeight;
    }

    public void setAvgWeight(Double avgWeight) {
        this.avgWeight = avgWeight;
    }

    public Integer getNormalBpCount() {
        return normalBpCount;
    }

    public void setNormalBpCount(Integer normalBpCount) {
        this.normalBpCount = normalBpCount;
    }

    public Integer getTotalBpCount() {
        return totalBpCount;
    }

    public void setTotalBpCount(Integer totalBpCount) {
        this.totalBpCount = totalBpCount;
    }

    public Double getBpComplianceRate() {
        return bpComplianceRate;
    }

    public void setBpComplianceRate(Double bpComplianceRate) {
        this.bpComplianceRate = bpComplianceRate;
    }

    public Double getMedicationCompliance() {
        return medicationCompliance;
    }

    public void setMedicationCompliance(Double medicationCompliance) {
        this.medicationCompliance = medicationCompliance;
    }

    public Integer getRecordDays() {
        return recordDays;
    }

    public void setRecordDays(Integer recordDays) {
        this.recordDays = recordDays;
    }

    public Map<String, MetricStatistics> getMetricStats() {
        return metricStats;
    }

    public void setMetricStats(Map<String, MetricStatistics> metricStats) {
        this.metricStats = metricStats;
    }

    /**
     * 指标统计
     */
    @Schema(description = "指标统计")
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

        // Getters and Setters
        public Double getAvg() {
            return avg;
        }

        public void setAvg(Double avg) {
            this.avg = avg;
        }

        public Double getMax() {
            return max;
        }

        public void setMax(Double max) {
            this.max = max;
        }

        public Double getMin() {
            return min;
        }

        public void setMin(Double min) {
            this.min = min;
        }

        public Integer getNormalCount() {
            return normalCount;
        }

        public void setNormalCount(Integer normalCount) {
            this.normalCount = normalCount;
        }

        public Integer getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(Integer totalCount) {
            this.totalCount = totalCount;
        }
    }
}
