package com.health.support.gamification.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 积分交易记录实体
 */
@Data
@Entity
@Table(name = "points_transactions", indexes = {
        @Index(name = "idx_patient_id", columnList = "patient_id"),
        @Index(name = "idx_transaction_type", columnList = "transaction_type"),
        @Index(name = "idx_created_at", columnList = "created_at")
})
public class PointsTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 患者ID
     */
    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    /**
     * 交易类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 50)
    private TransactionType transactionType;

    /**
     * 积分变化（正数为增加，负数为减少）
     */
    @Column(name = "points_change", nullable = false)
    private Integer pointsChange;

    /**
     * 变化前积分
     */
    @Column(name = "points_before", nullable = false)
    private Integer pointsBefore;

    /**
     * 变化后积分
     */
    @Column(name = "points_after", nullable = false)
    private Integer pointsAfter;

    /**
     * 关联任务ID
     */
    @Column(name = "task_id")
    private Long taskId;

    /**
     * 关联徽章ID
     */
    @Column(name = "badge_id")
    private Long badgeId;

    /**
     * 交易描述
     */
    @Column(name = "description", length = 200)
    private String description;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    /**
     * 交易类型
     */
    public enum TransactionType {
        TASK_REWARD,        // 任务奖励
        BADGE_EARNED,       // 徽章奖励
        CHECK_IN,           // 签到奖励
        LEVEL_UP,           // 升级奖励
        REWARD_REDEMPTION,  // 奖励兑换
        SYSTEM_ADJUSTMENT,  // 系统调整
        REFUND,             // 退款返还
        EXPIRED             // 积分过期
    }
}
