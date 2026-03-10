package com.health.support.gamification.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 奖励兑换记录实体
 */
@Data
@Entity
@Table(name = "reward_redemptions", indexes = {
        @Index(name = "idx_patient_id", columnList = "patient_id"),
        @Index(name = "idx_reward_id", columnList = "reward_id"),
        @Index(name = "idx_redeemed_at", columnList = "redeemed_at")
})
public class RewardRedemption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 患者ID
     */
    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    /**
     * 奖励ID
     */
    @Column(name = "reward_id", nullable = false)
    private Long rewardId;

    /**
     * 兑换积分
     */
    @Column(name = "points_spent", nullable = false)
    private Integer pointsSpent;

    /**
     * 兑换数量
     */
    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;

    /**
     * 兑换状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RedemptionStatus status;

    /**
     * 兑换时间
     */
    @Column(name = "redeemed_at", nullable = false)
    private LocalDateTime redeemedAt;

    /**
     * 处理时间
     */
    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    /**
     * 收货信息（JSON格式）
     */
    @Column(name = "shipping_info", columnDefinition = "JSONB")
    private String shippingInfo;

    /**
     * 物流单号
     */
    @Column(name = "tracking_number")
    private String trackingNumber;

    /**
     * 备注
     */
    @Column(name = "notes")
    private String notes;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (redeemedAt == null) {
            redeemedAt = LocalDateTime.now();
        }
        if (status == null) {
            status = RedemptionStatus.PENDING;
        }
    }

    /**
     * 兑换状态
     */
    public enum RedemptionStatus {
        PENDING,    // 待处理
        APPROVED,   // 已批准
        SHIPPED,    // 已发货
        COMPLETED,  // 已完成
        CANCELLED,  // 已取消
        REJECTED    // 已拒绝
    }
}
