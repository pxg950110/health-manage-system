package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 检验预警规则表
 * 定义检验项目的预警规则配置
 */
@Data
@Entity
@Table(name = "lab_alert_rule", indexes = {
    @Index(name = "idx_lab_alert_rule_item", columnList = "item_code"),
    @Index(name = "idx_lab_alert_rule_type", columnList = "rule_type"),
    @Index(name = "idx_lab_alert_rule_enabled", columnList = "enabled"),
    @Index(name = "idx_lab_alert_rule_severity", columnList = "severity")
})
public class LabAlertRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 规则名称
     */
    @Column(name = "rule_name", nullable = false, length = 100)
    private String ruleName;

    /**
     * 项目编码
     */
    @Column(name = "item_code", nullable = false, length = 50)
    private String itemCode;

    /**
     * 项目名称
     */
    @Column(name = "item_name", length = 200)
    private String itemName;

    /**
     * 规则类型（CRITICAL-危急值, ABNORMAL-异常, TREND-趋势, DELTA-变化）
     */
    @Column(name = "rule_type", nullable = false, length = 20)
    private String ruleType;

    /**
     * 严重程度（CRITICAL-严重, HIGH-高, MEDIUM-中, LOW-低）
     */
    @Column(name = "severity", nullable = false, length = 20)
    private String severity;

    /**
     * 阈值上限
     */
    @Column(name = "max_threshold", precision = 19, scale = 4)
    private BigDecimal maxThreshold;

    /**
     * 阈值下限
     */
    @Column(name = "min_threshold", precision = 19, scale = 4)
    private BigDecimal minThreshold;

    /**
     * 变化百分比阈值
     */
    @Column(name = "delta_threshold", precision = 19, scale = 4)
    private BigDecimal deltaThreshold;

    /**
     * 连续异常次数阈值
     */
    @Column(name = "consecutive_count")
    private Integer consecutiveCount;

    /**
     * 是否启用
     */
    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;

    /**
     * 性别限制
     */
    @Column(name = "gender_limit", length = 10)
    private String genderLimit = "ALL";

    /**
     * 年龄下限
     */
    @Column(name = "age_min")
    private Integer ageMin;

    /**
     * 年龄上限
     */
    @Column(name = "age_max")
    private Integer ageMax;

    /**
     * 预警消息模板
     */
    @Column(name = "message_template", columnDefinition = "TEXT")
    private String messageTemplate;

    /**
     * 建议措施
     */
    @Column(name = "recommendation", columnDefinition = "TEXT")
    private String recommendation;

    /**
     * 是否启用通知
     */
    @Column(name = "enable_notification")
    private Boolean enableNotification = false;

    /**
     * 通知方式
     */
    @Column(name = "notification_type", length = 20)
    private String notificationType = "ALL";

    /**
     * 优先级（数字越大优先级越高）
     */
    @Column(name = "priority")
    private Integer priority = 0;

    /**
     * 备注
     */
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    /**
     * 创建时间
     */
    @Column(name = "created_at", updatable = false)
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
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
