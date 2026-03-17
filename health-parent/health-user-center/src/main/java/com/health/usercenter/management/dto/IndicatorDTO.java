package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 专病指标监测DTO
 */
@Schema(description = "专病指标监测DTO")
public class IndicatorDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "专病档案ID")
    private Long recordId;

    @Schema(description = "患者ID")
    private Long patientId;

    @Schema(description = "专病类型ID")
    private Long diseaseTypeId;

    @Schema(description = "指标编码")
    private String indicatorCode;

    @Schema(description = "指标名称")
    private String indicatorName;

    @Schema(description = "指标值")
    private BigDecimal indicatorValue;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "测量时间")
    private LocalDateTime measureDate;

    @Schema(description = "测量方法")
    private String measureMethod;

    @Schema(description = "是否异常")
    private Boolean isAbnormal;

    @Schema(description = "参考范围")
    private String referenceRange;

    @Schema(description = "备注")
    private String notes;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRecordId() { return recordId; }
    public void setRecordId(Long recordId) { this.recordId = recordId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getDiseaseTypeId() { return diseaseTypeId; }
    public void setDiseaseTypeId(Long diseaseTypeId) { this.diseaseTypeId = diseaseTypeId; }

    public String getIndicatorCode() { return indicatorCode; }
    public void setIndicatorCode(String indicatorCode) { this.indicatorCode = indicatorCode; }

    public String getIndicatorName() { return indicatorName; }
    public void setIndicatorName(String indicatorName) { this.indicatorName = indicatorName; }

    public BigDecimal getIndicatorValue() { return indicatorValue; }
    public void setIndicatorValue(BigDecimal indicatorValue) { this.indicatorValue = indicatorValue; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public LocalDateTime getMeasureDate() { return measureDate; }
    public void setMeasureDate(LocalDateTime measureDate) { this.measureDate = measureDate; }

    public String getMeasureMethod() { return measureMethod; }
    public void setMeasureMethod(String measureMethod) { this.measureMethod = measureMethod; }

    public Boolean getIsAbnormal() { return isAbnormal; }
    public void setIsAbnormal(Boolean isAbnormal) { this.isAbnormal = isAbnormal; }

    public String getReferenceRange() { return referenceRange; }
    public void setReferenceRange(String referenceRange) { this.referenceRange = referenceRange; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
