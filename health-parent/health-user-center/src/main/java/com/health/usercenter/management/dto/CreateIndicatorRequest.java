package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 创建专病指标请求DTO
 */
@Schema(description = "创建专病指标请求")
public class CreateIndicatorRequest {

    @Schema(description = "指标编码", required = true)
    private String indicatorCode;

    @Schema(description = "指标名称", required = true)
    private String indicatorName;

    @Schema(description = "指标值", required = true)
    private BigDecimal indicatorValue;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "测量时间")
    private LocalDateTime measureDate;

    @Schema(description = "测量方法(device/manual/lab)")
    private String measureMethod;

    @Schema(description = "是否异常")
    private Boolean isAbnormal;

    @Schema(description = "参考范围")
    private String referenceRange;

    @Schema(description = "备注")
    private String notes;

    // Getters and Setters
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
}
