package com.health.alert.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 预警规则实体类
 */
@Data
@Entity
@Table(name = "alert_rules", indexes = {
        @Index(name = "idx_rule_type", columnList = "rule_type"),
        @Index(name = "idx_is_active", columnList = "is_active")
})
public class AlertRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 规则名称
     */
    @Column(nullable = false, length = 200)
    private String name;

    /**
     * 规则代码
     */
    @Column(name = "rule_code", unique = true, nullable = false, length = 100)
    private String ruleCode;

    /**
     * 规则类型: BLOOD_PRESSURE, BLOOD_GLUCOSE, HEART_RATE, MEDICATION
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false, length = 50)
    private Alert.AlertType ruleType;

    /**
     * 规则描述
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * 规则条件（JSON格式）
     * 例如: {"systolic": {"min": 140, "max": 90}, "diastolic": {"min": 90, "max": 60}}
     */
    @Column(name = "conditions", columnDefinition = "JSONB")
    private String conditions;

    /**
     * 触发的严重程度
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 20)
    private Alert.AlertSeverity severity;

    /**
     * 是否启用
     */
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    /**
     * 优先级（数字越大优先级越高）
     */
    @Column(name = "priority")
    private Integer priority;

    /**
     * 冷却时间（秒）- 同一患者相同规则触发间隔
     */
    @Column(name = "cooldown_seconds")
    private Integer cooldownSeconds;

    /**
     * 通知渠道（JSON数组）
     * 例如: ["websocket", "email", "sms"]
     */
    @Column(name = "notification_channels", columnDefinition = "JSONB")
    private String notificationChannels;

    /**
     * 创建人ID
     */
    @Column(name = "created_by", nullable = false)
    private Long createdBy;

    /**
     * 更新人ID
     */
    @Column(name = "updated_by")
    private Long updatedBy;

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
        if (isActive == null) {
            isActive = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
