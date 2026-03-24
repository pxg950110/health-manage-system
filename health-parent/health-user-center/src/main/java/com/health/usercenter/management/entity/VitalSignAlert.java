package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 生命体征预警实体类
 */
@Entity
@Table(name = "vital_sign_alerts")
public class VitalSignAlert {

    /**
     * 预警级别枚举
     */
    public enum AlertLevel {
        INFO("info", "提示"),
        WARNING("warning", "警告"),
        CRITICAL("critical", "危急");

        private final String code;
        private final String description;

        AlertLevel(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() { return code; }
        public String getDescription() { return description; }

        public static AlertLevel fromCode(String code) {
            for (AlertLevel level : values()) {
                if (level.code.equalsIgnoreCase(code)) {
                    return level;
                }
            }
            return INFO;
        }
    }

    /**
     * 预警状态枚举
     */
    public enum AlertStatus {
        ACTIVE("active", "活跃"),
        ACKNOWLEDGED("acknowledged", "已确认"),
        RESOLVED("resolved", "已解决"),
        DISMISSED("dismissed", "已忽略");

        private final String code;
        private final String description;

        AlertStatus(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() { return code; }
        public String getDescription() { return description; }

        public static AlertStatus fromCode(String code) {
            for (AlertStatus status : values()) {
                if (status.code.equalsIgnoreCase(code)) {
                    return status;
                }
            }
            return ACTIVE;
        }
    }

    /**
     * 指标类型枚举
     */
    public enum MetricType {
        BLOOD_PRESSURE_SYSTOLIC("blood_pressure_systolic", "收缩压", "mmHg"),
        BLOOD_PRESSURE_DIASTOLIC("blood_pressure_diastolic", "舒张压", "mmHg"),
        BLOOD_GLUCOSE("blood_glucose", "血糖", "mmol/L"),
        BLOOD_GLUCOSE_FASTING("blood_glucose_fasting", "空腹血糖", "mmol/L"),
        BLOOD_GLUCOSE_POSTPRANDIAL("blood_glucose_postprandial", "餐后血糖", "mmol/L"),
        HEART_RATE("heart_rate", "心率", "bpm"),
        SPO2("spo2", "血氧饱和度", "%"),
        TEMPERATURE("temperature", "体温", "℃"),
        RESPIRATORY_RATE("respiratory_rate", "呼吸频率", "bpm"),
        BMI("bmi", "体重指数", "kg/m²");

        private final String code;
        private final String description;
        private final String unit;

        MetricType(String code, String description, String unit) {
            this.code = code;
            this.description = description;
            this.unit = unit;
        }

        public String getCode() { return code; }
        public String getDescription() { return description; }
        public String getUnit() { return unit; }

        public static MetricType fromCode(String code) {
            for (MetricType type : values()) {
                if (type.code.equalsIgnoreCase(code)) {
                    return type;
                }
            }
            return null;
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "vital_sign_id")
    private Long vitalSignId;

    // 预警信息
    @Column(name = "metric_type", nullable = false, length = 50)
    private String metricType;

    @Column(name = "metric_value", precision = 10, scale = 2)
    private BigDecimal metricValue;

    @Column(name = "threshold_min", precision = 10, scale = 2)
    private BigDecimal thresholdMin;

    @Column(name = "threshold_max", precision = 10, scale = 2)
    private BigDecimal thresholdMax;

    @Column(name = "alert_level", nullable = false, length = 20)
    private String alertLevel;

    @Column(name = "alert_message", nullable = false, columnDefinition = "TEXT")
    private String alertMessage;

    @Column(name = "alert_rule_id")
    private Long alertRuleId;

    // 处理状态
    @Column(name = "status", length = 20)
    private String status = "active";

    @Column(name = "is_read")
    private Boolean isRead = false;

    // 处理信息
    @Column(name = "acknowledged_by")
    private Long acknowledgedBy;

    @Column(name = "acknowledged_at")
    private LocalDateTime acknowledgedAt;

    @Column(name = "resolved_by")
    private Long resolvedBy;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "resolution_note", columnDefinition = "TEXT")
    private String resolutionNote;

    // 通知状态
    @Column(name = "notification_sent")
    private Boolean notificationSent = false;

    @Column(name = "notification_sent_at")
    private LocalDateTime notificationSentAt;

    @Column(name = "notification_method", length = 50)
    private String notificationMethod;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getVitalSignId() { return vitalSignId; }
    public void setVitalSignId(Long vitalSignId) { this.vitalSignId = vitalSignId; }

    public String getMetricType() { return metricType; }
    public void setMetricType(String metricType) { this.metricType = metricType; }

    public BigDecimal getMetricValue() { return metricValue; }
    public void setMetricValue(BigDecimal metricValue) { this.metricValue = metricValue; }

    public BigDecimal getThresholdMin() { return thresholdMin; }
    public void setThresholdMin(BigDecimal thresholdMin) { this.thresholdMin = thresholdMin; }

    public BigDecimal getThresholdMax() { return thresholdMax; }
    public void setThresholdMax(BigDecimal thresholdMax) { this.thresholdMax = thresholdMax; }

    public String getAlertLevel() { return alertLevel; }
    public void setAlertLevel(String alertLevel) { this.alertLevel = alertLevel; }

    public String getAlertMessage() { return alertMessage; }
    public void setAlertMessage(String alertMessage) { this.alertMessage = alertMessage; }

    public Long getAlertRuleId() { return alertRuleId; }
    public void setAlertRuleId(Long alertRuleId) { this.alertRuleId = alertRuleId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Boolean getIsRead() { return isRead; }
    public void setIsRead(Boolean isRead) { this.isRead = isRead; }

    public Long getAcknowledgedBy() { return acknowledgedBy; }
    public void setAcknowledgedBy(Long acknowledgedBy) { this.acknowledgedBy = acknowledgedBy; }

    public LocalDateTime getAcknowledgedAt() { return acknowledgedAt; }
    public void setAcknowledgedAt(LocalDateTime acknowledgedAt) { this.acknowledgedAt = acknowledgedAt; }

    public Long getResolvedBy() { return resolvedBy; }
    public void setResolvedBy(Long resolvedBy) { this.resolvedBy = resolvedBy; }

    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }

    public String getResolutionNote() { return resolutionNote; }
    public void setResolutionNote(String resolutionNote) { this.resolutionNote = resolutionNote; }

    public Boolean getNotificationSent() { return notificationSent; }
    public void setNotificationSent(Boolean notificationSent) { this.notificationSent = notificationSent; }

    public LocalDateTime getNotificationSentAt() { return notificationSentAt; }
    public void setNotificationSentAt(LocalDateTime notificationSentAt) { this.notificationSentAt = notificationSentAt; }

    public String getNotificationMethod() { return notificationMethod; }
    public void setNotificationMethod(String notificationMethod) { this.notificationMethod = notificationMethod; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
