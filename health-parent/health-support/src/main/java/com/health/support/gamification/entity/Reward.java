package com.health.support.gamification.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * 奖励商品实体
 */
@Data
@Entity
@Table(name = "rewards", indexes = {
        @Index(name = "idx_category", columnList = "category"),
        @Index(name = "idx_points_required", columnList = "points_required"),
        @Index(name = "idx_is_available", columnList = "is_available")
})
public class Reward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 商品编码
     */
    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    /**
     * 商品名称
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * 商品描述
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 商品类别
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private RewardCategory category;

    /**
     * 所需积分
     */
    @Column(name = "points_required", nullable = false)
    private Integer pointsRequired;

    /**
     * 库存数量
     */
    @Column(name = "stock_quantity")
    private Integer stockQuantity;

    /**
     * 商品图片URL
     */
    @Column(name = "image_url")
    private String imageUrl;

    /**
     * 是否可兑换
     */
    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable = true;

    /**
     * 兑换限制（每人限兑数量）
     */
    @Column(name = "redemption_limit")
    private Integer redemptionLimit;

    /**
     * 排序顺序
     */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private java.time.LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
        updatedAt = java.time.LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = java.time.LocalDateTime.now();
    }

    /**
     * 奖励类别
     */
    public enum RewardCategory {
        PHYSICAL,    // 实物商品
        VIRTUAL,     // 虚拟商品
        COUPON,      // 优惠券
        SERVICE,     // 服务
        PRIVILEGE    // 特权
    }
}
