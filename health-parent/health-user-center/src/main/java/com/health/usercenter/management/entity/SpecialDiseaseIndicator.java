package com.health.usercenter.management.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 专病指标监测实体类
 * 用于记录患者专病相关指标的监测数据
 */
@Entity
@Table(name = "special_disease_indicators", indexes = {
    @Index(name = "idx_indicator_record_id", columnList = "record_id"),
    @Index(name = "idx_indicator_patient_id", columnList = "patient_id"),
    @Index(name = "idx_indicator_disease_type_id", columnList = "disease_type_id"),
    @Index(name = "idx_indicator_code", columnList = "indicator_code"),
    @Index(name = "idx_measure_date", columnList = "measure_date")
})
@Getter
@Setter
@Schema(description = "专病指标监测")
public class SpecialDiseaseIndicator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "主键ID")
    private Long id;

    @Column(name = "record_id", nullable = false)
    @Schema(description = "专病档案ID")
    private Long recordId;

    @Column(name = "patient_id", nullable = false)
    @Schema(description = "患者ID")
    private Long patientId;

    @Column(name = "disease_type_id", nullable = false)
    @Schema(description = "专病类型ID")
    private Long diseaseTypeId;

    @Column(name = "indicator_code", length = 50, nullable = false)
    @Schema(description = "指标编码")
    private String indicatorCode;

    @Column(name = "indicator_name", length = 100, nullable = false)
    @Schema(description = "指标名称")
    private String indicatorName;

    @Column(name = "indicator_value", precision = 12, scale = 4)
    @Schema(description = "指标值")
    private BigDecimal indicatorValue;

    @Column(length = 20)
    @Schema(description = "单位")
    private String unit;

    @Column(name = "measure_date", nullable = false)
    @Schema(description = "测量时间")
    private LocalDateTime measureDate;

    @Column(name = "measure_method", length = 50)
    @Schema(description = "测量方法(device/manual/lab)")
    private String measureMethod;

    @Column(name = "is_abnormal")
    @Schema(description = "是否异常")
    private Boolean isAbnormal;

    @Column(name = "reference_range", length = 100)
    @Schema(description = "参考范围")
    private String referenceRange;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "备注")
    private String notes;

    @Column(name = "created_at", updatable = false)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (measureDate == null) {
            measureDate = LocalDateTime.now();
        }
        if (isAbnormal == null) {
            isAbnormal = false;
        }
    }
}
