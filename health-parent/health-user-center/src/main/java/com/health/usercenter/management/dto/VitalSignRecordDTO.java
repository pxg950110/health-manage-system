package com.health.usercenter.management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 生命体征记录DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VitalSignRecordDTO {
    private Long id;
    private Long patientId;
    private String patientName;
    private LocalDateTime recordDate;
    private String recordSource;

    // 血压
    private BigDecimal bloodPressureSystolic;
    private BigDecimal bloodPressureDiastolic;
    private String bloodPressurePosition;
    private String bloodPressureArm;
    private String bloodPressureLevel;                  // 血压等级评估

    // 血糖
    private BigDecimal bloodGlucose;
    private String bloodGlucoseType;
    private String bloodGlucoseUnit;
    private String bloodGlucoseLevel;                   // 血糖等级评估

    // 心率
    private Integer heartRate;
    private String heartRhythm;
    private BigDecimal heartRateVariability;
    private String heartRateLevel;                      // 心率等级评估

    // 血氧
    private BigDecimal spo2;
    private String spo2Status;
    private String spo2Level;                           // 血氧等级评估

    // 体温
    private BigDecimal temperature;
    private String temperatureType;
    private String temperatureLevel;                    // 体温等级评估

    // 呼吸
    private Integer respiratoryRate;

    // 体重
    private BigDecimal weight;
    private BigDecimal height;
    private BigDecimal bmi;
    private BigDecimal waistCircumference;
    private BigDecimal hipCircumference;
    private BigDecimal waistHipRatio;

    // 其他
    private Integer painScore;
    private String consciousnessLevel;

    private String notes;

    // 记录信息
    private Long recordedBy;
    private String recordedByName;
    private String deviceId;
    private String location;

    // 验证信息
    private Boolean isVerified;
    private Long verifiedBy;
    private String verifiedByName;
    private LocalDateTime verifiedAt;

    // 告警标记
    private Boolean hasAlert;
    private String alertLevel;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
