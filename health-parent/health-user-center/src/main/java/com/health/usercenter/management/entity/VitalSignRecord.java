package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 生命体征记录实体类
 */
@Entity
@Table(name = "vital_sign_records")
public class VitalSignRecord {

    /**
     * 记录来源枚举
     */
    public enum RecordSource {
        MANUAL("manual", "手动录入"),
        DEVICE("device", "设备采集"),
        IMPORT("import", "数据导入");

        private final String code;
        private final String description;

        RecordSource(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() { return code; }
        public String getDescription() { return description; }
    }

    /**
     * 血糖类型枚举
     */
    public enum GlucoseType {
        FASTING("fasting", "空腹"),
        POSTPRANDIAL_2H("postprandial_2h", "餐后2小时"),
        RANDOM("random", "随机"),
        BEFORE_MEAL("before_meal", "餐前"),
        BEDTIME("bedtime", "睡前");

        private final String code;
        private final String description;

        GlucoseType(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() { return code; }
        public String getDescription() { return description; }
    }

    /**
     * 心律类型枚举
     */
    public enum HeartRhythm {
        REGULAR("regular", "规律"),
        IRREGULAR("irregular", "不规律");

        private final String code;
        private final String description;

        HeartRhythm(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() { return code; }
        public String getDescription() { return description; }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "record_date", nullable = false)
    private LocalDateTime recordDate;

    @Column(name = "record_source", length = 50)
    private String recordSource = "manual";

    // 血压相关
    @Column(name = "blood_pressure_systolic", precision = 6, scale = 2)
    private BigDecimal bloodPressureSystolic;

    @Column(name = "blood_pressure_diastolic", precision = 6, scale = 2)
    private BigDecimal bloodPressureDiastolic;

    @Column(name = "blood_pressure_position", length = 20)
    private String bloodPressurePosition;

    @Column(name = "blood_pressure_arm", length = 20)
    private String bloodPressureArm;

    @Column(name = "blood_pressure_level", length = 20)
    private String bloodPressureLevel;

    // 血糖相关
    @Column(name = "blood_glucose", precision = 6, scale = 2)
    private BigDecimal bloodGlucose;

    @Column(name = "blood_glucose_type", length = 30)
    private String bloodGlucoseType;

    @Column(name = "blood_glucose_unit", length = 20)
    private String bloodGlucoseUnit = "mmol/L";

    // 心率相关
    @Column(name = "heart_rate")
    private Integer heartRate;

    @Column(name = "heart_rhythm", length = 30)
    private String heartRhythm;

    @Column(name = "heart_rate_variability", precision = 6, scale = 2)
    private BigDecimal heartRateVariability;

    @Column(name = "heart_rate_level", length = 20)
    private String heartRateLevel;

    // 血氧相关
    @Column(name = "spo2", precision = 5, scale = 2)
    private BigDecimal spo2;

    @Column(name = "spo2_status", length = 20)
    private String spo2Status;

    @Column(name = "spo2_level", length = 20)
    private String spo2Level;

    // 体温相关
    @Column(name = "temperature", precision = 4, scale = 2)
    private BigDecimal temperature;

    @Column(name = "temperature_type", length = 20)
    private String temperatureType;

    // 呼吸相关
    @Column(name = "respiratory_rate")
    private Integer respiratoryRate;

    // 体重相关
    @Column(name = "weight", precision = 6, scale = 2)
    private BigDecimal weight;

    @Column(name = "height", precision = 6, scale = 2)
    private BigDecimal height;

    @Column(name = "bmi", precision = 5, scale = 2)
    private BigDecimal bmi;

    @Column(name = "waist_circumference", precision = 6, scale = 2)
    private BigDecimal waistCircumference;

    @Column(name = "hip_circumference", precision = 6, scale = 2)
    private BigDecimal hipCircumference;

    @Column(name = "waist_hip_ratio", precision = 5, scale = 4)
    private BigDecimal waistHipRatio;

    // 其他
    @Column(name = "pain_score")
    private Integer painScore;

    @Column(name = "consciousness_level", length = 20)
    private String consciousnessLevel;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    // 记录信息
    @Column(name = "recorded_by")
    private Long recordedBy;

    @Column(name = "device_id", length = 100)
    private String deviceId;

    @Column(name = "location", length = 100)
    private String location;

    @Column(name = "is_verified")
    private Boolean isVerified = false;

    @Column(name = "verified_by")
    private Long verifiedBy;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (recordDate == null) {
            recordDate = LocalDateTime.now();
        }
        // 自动计算BMI
        calculateBMI();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        calculateBMI();
    }

    /**
     * 计算BMI
     */
    private void calculateBMI() {
        if (weight != null && height != null && height.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal heightInMeters = height.divide(new BigDecimal("100"), 4, BigDecimal.ROUND_HALF_UP);
            bmi = weight.divide(heightInMeters.pow(2), 2, BigDecimal.ROUND_HALF_UP);
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public LocalDateTime getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDateTime recordDate) { this.recordDate = recordDate; }

    public String getRecordSource() { return recordSource; }
    public void setRecordSource(String recordSource) { this.recordSource = recordSource; }

    public BigDecimal getBloodPressureSystolic() { return bloodPressureSystolic; }
    public void setBloodPressureSystolic(BigDecimal bloodPressureSystolic) { this.bloodPressureSystolic = bloodPressureSystolic; }

    public BigDecimal getBloodPressureDiastolic() { return bloodPressureDiastolic; }
    public void setBloodPressureDiastolic(BigDecimal bloodPressureDiastolic) { this.bloodPressureDiastolic = bloodPressureDiastolic; }

    public String getBloodPressurePosition() { return bloodPressurePosition; }
    public void setBloodPressurePosition(String bloodPressurePosition) { this.bloodPressurePosition = bloodPressurePosition; }

    public String getBloodPressureArm() { return bloodPressureArm; }
    public void setBloodPressureArm(String bloodPressureArm) { this.bloodPressureArm = bloodPressureArm; }

    public String getBloodPressureLevel() { return bloodPressureLevel; }
    public void setBloodPressureLevel(String bloodPressureLevel) { this.bloodPressureLevel = bloodPressureLevel; }

    public BigDecimal getBloodGlucose() { return bloodGlucose; }
    public void setBloodGlucose(BigDecimal bloodGlucose) { this.bloodGlucose = bloodGlucose; }

    public String getBloodGlucoseType() { return bloodGlucoseType; }
    public void setBloodGlucoseType(String bloodGlucoseType) { this.bloodGlucoseType = bloodGlucoseType; }

    public String getBloodGlucoseUnit() { return bloodGlucoseUnit; }
    public void setBloodGlucoseUnit(String bloodGlucoseUnit) { this.bloodGlucoseUnit = bloodGlucoseUnit; }

    public Integer getHeartRate() { return heartRate; }
    public void setHeartRate(Integer heartRate) { this.heartRate = heartRate; }

    public String getHeartRhythm() { return heartRhythm; }
    public void setHeartRhythm(String heartRhythm) { this.heartRhythm = heartRhythm; }

    public BigDecimal getHeartRateVariability() { return heartRateVariability; }
    public void setHeartRateVariability(BigDecimal heartRateVariability) { this.heartRateVariability = heartRateVariability; }

    public String getHeartRateLevel() { return heartRateLevel; }
    public void setHeartRateLevel(String heartRateLevel) { this.heartRateLevel = heartRateLevel; }

    public BigDecimal getSpo2() { return spo2; }
    public void setSpo2(BigDecimal spo2) { this.spo2 = spo2; }

    public String getSpo2Status() { return spo2Status; }
    public void setSpo2Status(String spo2Status) { this.spo2Status = spo2Status; }

    public String getSpo2Level() { return spo2Level; }
    public void setSpo2Level(String spo2Level) { this.spo2Level = spo2Level; }

    public BigDecimal getTemperature() { return temperature; }
    public void setTemperature(BigDecimal temperature) { this.temperature = temperature; }

    public String getTemperatureType() { return temperatureType; }
    public void setTemperatureType(String temperatureType) { this.temperatureType = temperatureType; }

    public Integer getRespiratoryRate() { return respiratoryRate; }
    public void setRespiratoryRate(Integer respiratoryRate) { this.respiratoryRate = respiratoryRate; }

    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }

    public BigDecimal getHeight() { return height; }
    public void setHeight(BigDecimal height) { this.height = height; }

    public BigDecimal getBmi() { return bmi; }
    public void setBmi(BigDecimal bmi) { this.bmi = bmi; }

    public BigDecimal getWaistCircumference() { return waistCircumference; }
    public void setWaistCircumference(BigDecimal waistCircumference) { this.waistCircumference = waistCircumference; }

    public BigDecimal getHipCircumference() { return hipCircumference; }
    public void setHipCircumference(BigDecimal hipCircumference) { this.hipCircumference = hipCircumference; }

    public BigDecimal getWaistHipRatio() { return waistHipRatio; }
    public void setWaistHipRatio(BigDecimal waistHipRatio) { this.waistHipRatio = waistHipRatio; }

    public Integer getPainScore() { return painScore; }
    public void setPainScore(Integer painScore) { this.painScore = painScore; }

    public String getConsciousnessLevel() { return consciousnessLevel; }
    public void setConsciousnessLevel(String consciousnessLevel) { this.consciousnessLevel = consciousnessLevel; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Long getRecordedBy() { return recordedBy; }
    public void setRecordedBy(Long recordedBy) { this.recordedBy = recordedBy; }

    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Boolean getIsVerified() { return isVerified; }
    public void setIsVerified(Boolean isVerified) { this.isVerified = isVerified; }

    public Long getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(Long verifiedBy) { this.verifiedBy = verifiedBy; }

    public LocalDateTime getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(LocalDateTime verifiedAt) { this.verifiedAt = verifiedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
