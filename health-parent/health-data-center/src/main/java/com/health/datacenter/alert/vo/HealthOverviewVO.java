package com.health.datacenter.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * 健康概览VO
 */
@Schema(description = "患者健康数据概览")
public class HealthOverviewVO {

    @Schema(description = "患者ID")
    private Long patientId;

    @Schema(description = "患者姓名")
    private String patientName;

    @Schema(description = "最新血压")
    private BloodPressureVO latestBloodPressure;

    @Schema(description = "最新血糖")
    private BloodGlucoseVO latestBloodGlucose;

    @Schema(description = "最新心率")
    private HeartRateVO latestHeartRate;

    @Schema(description = "最新体重")
    private WeightVO latestWeight;

    @Schema(description = "BMI")
    private Double bmi;

    @Schema(description = "健康评分")
    private Integer healthScore;

    @Schema(description = "预警数量")
    private Integer alertCount;

    @Schema(description = "未读预警数量")
    private Integer unreadAlertCount;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    // Getters and Setters
    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public BloodPressureVO getLatestBloodPressure() {
        return latestBloodPressure;
    }

    public void setLatestBloodPressure(BloodPressureVO latestBloodPressure) {
        this.latestBloodPressure = latestBloodPressure;
    }

    public BloodGlucoseVO getLatestBloodGlucose() {
        return latestBloodGlucose;
    }

    public void setLatestBloodGlucose(BloodGlucoseVO latestBloodGlucose) {
        this.latestBloodGlucose = latestBloodGlucose;
    }

    public HeartRateVO getLatestHeartRate() {
        return latestHeartRate;
    }

    public void setLatestHeartRate(HeartRateVO latestHeartRate) {
        this.latestHeartRate = latestHeartRate;
    }

    public WeightVO getLatestWeight() {
        return latestWeight;
    }

    public void setLatestWeight(WeightVO latestWeight) {
        this.latestWeight = latestWeight;
    }

    public Double getBmi() {
        return bmi;
    }

    public void setBmi(Double bmi) {
        this.bmi = bmi;
    }

    public Integer getHealthScore() {
        return healthScore;
    }

    public void setHealthScore(Integer healthScore) {
        this.healthScore = healthScore;
    }

    public Integer getAlertCount() {
        return alertCount;
    }

    public void setAlertCount(Integer alertCount) {
        this.alertCount = alertCount;
    }

    public Integer getUnreadAlertCount() {
        return unreadAlertCount;
    }

    public void setUnreadAlertCount(Integer unreadAlertCount) {
        this.unreadAlertCount = unreadAlertCount;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 血压VO - 嵌套类
     */
    @Schema(description = "血压数据")
    public static class BloodPressureVO {

        @Schema(description = "收缩压(mmHg)")
        private Integer systolic;

        @Schema(description = "舒张压(mmHg)")
        private Integer diastolic;

        @Schema(description = "心率(次/分)")
        private Integer pulse;

        @Schema(description = "测量时间")
        private LocalDateTime measureTime;

        @Schema(description = "是否正常")
        private Boolean isNormal;

        @Schema(description = "状态")
        private String status;

        public Integer getSystolic() {
            return systolic;
        }

        public void setSystolic(Integer systolic) {
            this.systolic = systolic;
        }

        public Integer getDiastolic() {
            return diastolic;
        }

        public void setDiastolic(Integer diastolic) {
            this.diastolic = diastolic;
        }

        public Integer getPulse() {
            return pulse;
        }

        public void setPulse(Integer pulse) {
            this.pulse = pulse;
        }

        public LocalDateTime getMeasureTime() {
            return measureTime;
        }

        public void setMeasureTime(LocalDateTime measureTime) {
            this.measureTime = measureTime;
        }

        public Boolean getIsNormal() {
            return isNormal;
        }

        public void setIsNormal(Boolean isNormal) {
            this.isNormal = isNormal;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    /**
     * 血糖VO - 嵌套类
     */
    @Schema(description = "血糖数据")
    public static class BloodGlucoseVO {

        @Schema(description = "血糖值(mmol/L)")
        private Double glucose;

        @Schema(description = "测量类型")
        private String measureType;

        @Schema(description = "测量时间")
        private LocalDateTime measureTime;

        @Schema(description = "是否正常")
        private Boolean isNormal;

        @Schema(description = "状态")
        private String status;

        public Double getGlucose() {
            return glucose;
        }

        public void setGlucose(Double glucose) {
            this.glucose = glucose;
        }

        public String getMeasureType() {
            return measureType;
        }

        public void setMeasureType(String measureType) {
            this.measureType = measureType;
        }

        public LocalDateTime getMeasureTime() {
            return measureTime;
        }

        public void setMeasureTime(LocalDateTime measureTime) {
            this.measureTime = measureTime;
        }

        public Boolean getIsNormal() {
            return isNormal;
        }

        public void setIsNormal(Boolean isNormal) {
            this.isNormal = isNormal;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    /**
     * 心率VO - 嵌套类
     */
    @Schema(description = "心率数据")
    public static class HeartRateVO {

        @Schema(description = "心率(次/分)")
        private Integer heartRate;

        @Schema(description = "测量时间")
        private LocalDateTime measureTime;

        @Schema(description = "是否正常")
        private Boolean isNormal;

        @Schema(description = "状态")
        private String status;

        public Integer getHeartRate() {
            return heartRate;
        }

        public void setHeartRate(Integer heartRate) {
            this.heartRate = heartRate;
        }

        public LocalDateTime getMeasureTime() {
            return measureTime;
        }

        public void setMeasureTime(LocalDateTime measureTime) {
            this.measureTime = measureTime;
        }

        public Boolean getIsNormal() {
            return isNormal;
        }

        public void setIsNormal(Boolean isNormal) {
            this.isNormal = isNormal;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    /**
     * 体重VO - 嵌套类
     */
    @Schema(description = "体重数据")
    public static class WeightVO {

        @Schema(description = "体重(kg)")
        private Double weight;

        @Schema(description = "身高(cm)")
        private Integer height;

        @Schema(description = "BMI")
        private Double bmi;

        @Schema(description = "测量时间")
        private LocalDateTime measureTime;

        @Schema(description = "BMI状态")
        private String bmiStatus;

        public Double getWeight() {
            return weight;
        }

        public void setWeight(Double weight) {
            this.weight = weight;
        }

        public Integer getHeight() {
            return height;
        }

        public void setHeight(Integer height) {
            this.height = height;
        }

        public Double getBmi() {
            return bmi;
        }

        public void setBmi(Double bmi) {
            this.bmi = bmi;
        }

        public LocalDateTime getMeasureTime() {
            return measureTime;
        }

        public void setMeasureTime(LocalDateTime measureTime) {
            this.measureTime = measureTime;
        }

        public String getBmiStatus() {
            return bmiStatus;
        }

        public void setBmiStatus(String bmiStatus) {
            this.bmiStatus = bmiStatus;
        }
    }
}
