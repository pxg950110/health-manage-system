package com.health.datacenter.alert.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * 预警实体类
 */
@Entity
@Table(name = "alerts", indexes = {
        @Index(name = "idx_patient_id", columnList = "patient_id"),
        @Index(name = "idx_alert_type", columnList = "alert_type"),
        @Index(name = "idx_severity", columnList = "severity"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_created_at", columnList = "created_at")
})
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 患者ID
     */
    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    /**
     * 预警类型: BLOOD_PRESSURE(血压), BLOOD_GLUCOSE(血糖),
     * HEART_RATE(心率), MEDICATION(用药), COMPLIANCE(依从性)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "alert_type", nullable = false, length = 50)
    private AlertType alertType;

    /**
     * 预警严重程度: CRITICAL(紧急), HIGH(高), MEDIUM(中), LOW(低)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 20)
    private AlertSeverity severity;

    /**
     * 预警状态: PENDING(待处理), PROCESSING(处理中), RESOLVED(已解决), DISMISSED(已忽略)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AlertStatus status;

    /**
     * 预警标题
     */
    @Column(nullable = false, length = 200)
    private String title;

    /**
     * 预警描述
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * 触发预警的健康数据(JSON格式)
     */
    @Column(name = "health_data", columnDefinition = "JSONB")
    private String healthData;

    /**
     * 当前值
     */
    @Column(name = "current_value")
    private Double currentValue;

    /**
     * 参考范围（正常值范围）
     */
    @Column(name = "reference_range", length = 100)
    private String referenceRange;

    /**
     * 触发的预警规则ID
     */
    @Column(name = "rule_id")
    private Long ruleId;

    /**
     * 预测风险等级（1-5）
     */
    @Column(name = "risk_level")
    private Integer riskLevel;

    /**
     * 处理人ID
     */
    @Column(name = "handled_by")
    private Long handledBy;

    /**
     * 处理时间
     */
    @Column(name = "handled_at")
    private LocalDateTime handledAt;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = AlertStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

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

    public AlertType getAlertType() {
        return alertType;
    }

    public void setAlertType(AlertType alertType) {
        this.alertType = alertType;
    }

    public AlertSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(AlertSeverity severity) {
        this.severity = severity;
    }

    public AlertStatus getStatus() {
        return status;
    }

    public void setStatus(AlertStatus status) {
        this.status = status;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getHealthData() {
        return healthData;
    }

    public void setHealthData(String healthData) {
        this.healthData = healthData;
    }

    public Double getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(Double currentValue) {
        this.currentValue = currentValue;
    }

    public String getReferenceRange() {
        return referenceRange;
    }

    public void setReferenceRange(String referenceRange) {
        this.referenceRange = referenceRange;
    }

    public Long getRuleId() {
        return ruleId;
    }

    public void setRuleId(Long ruleId) {
        this.ruleId = ruleId;
    }

    public Integer getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(Integer riskLevel) {
        this.riskLevel = riskLevel;
    }

    public Long getHandledBy() {
        return handledBy;
    }

    public void setHandledBy(Long handledBy) {
        this.handledBy = handledBy;
    }

    public LocalDateTime getHandledAt() {
        return handledAt;
    }

    public void setHandledAt(LocalDateTime handledAt) {
        this.handledAt = handledAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // 别名方法，用于兼容旧代码
    public String getAlertLevel() {
        return severity != null ? severity.name() : null;
    }

    public void setAlertLevel(String alertLevel) {
        if (alertLevel != null) {
            this.severity = AlertSeverity.valueOf(alertLevel);
        }
    }

    public String getMessage() {
        return description;
    }

    public void setMessage(String message) {
        this.description = message;
    }

    public Integer getPriority() {
        return riskLevel;
    }

    public void setPriority(Integer priority) {
        this.riskLevel = priority;
    }

    public LocalDateTime getCreatedTime() {
        return createdAt;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdAt = createdTime;
    }

    /**
     * 预警类型枚举
     */
    public enum AlertType {
        BLOOD_PRESSURE,    // 血压预警
        BLOOD_GLUCOSE,     // 血糖预警
        HEART_RATE,        // 心率预警
        MEDICATION,        // 用药预警
        COMPLIANCE,        // 依从性预警
        WEIGHT,            // 体重预警
        ACTIVITY           // 活动预警
    }

    /**
     * 预警严重程度枚举
     */
    public enum AlertSeverity {
        CRITICAL,  // 紧急 - 需要立即处理
        HIGH,      // 高 - 需要尽快处理
        MEDIUM,    // 中 - 需要关注
        LOW        // 低 - 仅供参考
    }

    /**
     * 预警状态枚举
     */
    public enum AlertStatus {
        PENDING,    // 待处理
        PROCESSING, // 处理中
        RESOLVED,   // 已解决
        DISMISSED   // 已忽略
    }
}
