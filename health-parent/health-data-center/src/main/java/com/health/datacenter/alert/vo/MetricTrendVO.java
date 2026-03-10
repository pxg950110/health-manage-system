package com.health.datacenter.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 指标趋势VO
 */
@Schema(description = "健康指标趋势数据")
public class MetricTrendVO {

    @Schema(description = "日期")
    private String date;

    @Schema(description = "时间")
    private String time;

    @Schema(description = "数值")
    private Double value;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "参考最小值")
    private Double referenceMin;

    @Schema(description = "参考最大值")
    private Double referenceMax;

    @Schema(description = "是否异常")
    private Boolean abnormal;

    // Getters and Setters
    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Double getReferenceMin() {
        return referenceMin;
    }

    public void setReferenceMin(Double referenceMin) {
        this.referenceMin = referenceMin;
    }

    public Double getReferenceMax() {
        return referenceMax;
    }

    public void setReferenceMax(Double referenceMax) {
        this.referenceMax = referenceMax;
    }

    public Boolean getAbnormal() {
        return abnormal;
    }

    public void setAbnormal(Boolean abnormal) {
        this.abnormal = abnormal;
    }
}
