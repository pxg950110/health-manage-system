package com.health.datacenter.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

/**
 * 健康数据对比VO
 */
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

    // Getters and Setters
    public String getComparePeriod() {
        return comparePeriod;
    }

    public void setComparePeriod(String comparePeriod) {
        this.comparePeriod = comparePeriod;
    }

    public String getDateRange() {
        return dateRange;
    }

    public void setDateRange(String dateRange) {
        this.dateRange = dateRange;
    }

    public ComparisonData getCurrent() {
        return current;
    }

    public void setCurrent(ComparisonData current) {
        this.current = current;
    }

    public ComparisonData getPrevious() {
        return previous;
    }

    public void setPrevious(ComparisonData previous) {
        this.previous = previous;
    }

    public Map<String, ChangeInfo> getChanges() {
        return changes;
    }

    public void setChanges(Map<String, ChangeInfo> changes) {
        this.changes = changes;
    }

    /**
     * 对比数据
     */
    @Schema(description = "对比数据")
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

        // Getters and Setters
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

        public Double getAvgGlucose() {
            return avgGlucose;
        }

        public void setAvgGlucose(Double avgGlucose) {
            this.avgGlucose = avgGlucose;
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

        public Double getMedicationCompliance() {
            return medicationCompliance;
        }

        public void setMedicationCompliance(Double medicationCompliance) {
            this.medicationCompliance = medicationCompliance;
        }
    }

    /**
     * 变化信息
     */
    @Schema(description = "变化信息")
    public static class ChangeInfo {
        @Schema(description = "变化值")
        private Double value;

        @Schema(description = "变化百分比")
        private Double percent;

        @Schema(description = "趋势（up/improve/down/worsen）")
        private String trend;

        @Schema(description = "评价")
        private String evaluation;

        // Getters and Setters
        public Double getValue() {
            return value;
        }

        public void setValue(Double value) {
            this.value = value;
        }

        public Double getPercent() {
            return percent;
        }

        public void setPercent(Double percent) {
            this.percent = percent;
        }

        public String getTrend() {
            return trend;
        }

        public void setTrend(String trend) {
            this.trend = trend;
        }

        public String getEvaluation() {
            return evaluation;
        }

        public void setEvaluation(String evaluation) {
            this.evaluation = evaluation;
        }
    }
}
