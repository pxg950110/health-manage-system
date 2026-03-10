package com.health.datacenter.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * 异常数据VO
 */
@Schema(description = "异常健康数据")
public class AbnormalDataVO {

    @Schema(description = "数据ID")
    private Long id;

    @Schema(description = "患者ID")
    private Long patientId;

    @Schema(description = "数据类型")
    private String dataType;

    @Schema(description = "指标名称")
    private String metricName;

    @Schema(description = "检测值")
    private String detectedValue;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "正常范围最小值")
    private String normalMin;

    @Schema(description = "正常范围最大值")
    private String normalMax;

    @Schema(description = "严重程度")
    private String severity;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "测量时间")
    private LocalDateTime measureTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    public String getMetricName() {
        return metricName;
    }

    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }

    public String getDetectedValue() {
        return detectedValue;
    }

    public void setDetectedValue(String detectedValue) {
        this.detectedValue = detectedValue;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getNormalMin() {
        return normalMin;
    }

    public void setNormalMin(String normalMin) {
        this.normalMin = normalMin;
    }

    public String getNormalMax() {
        return normalMax;
    }

    public void setNormalMax(String normalMax) {
        this.normalMax = normalMax;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getMeasureTime() {
        return measureTime;
    }

    public void setMeasureTime(LocalDateTime measureTime) {
        this.measureTime = measureTime;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
