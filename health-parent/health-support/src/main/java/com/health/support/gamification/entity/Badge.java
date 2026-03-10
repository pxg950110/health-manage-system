package com.health.support.gamification.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 徽章实体
 */
@Data
@Entity
@Table(name = "badges", indexes = {
        @Index(name = "idx_category", columnList = "category"),
        @Index(name = "idx_level", columnList = "required_level")
})
public class Badge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 徽章编码
     */
    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    /**
     * 徽章名称
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * 徽章描述
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 徽章类别（健康/运动/饮食/用药/检查等）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private BadgeCategory category;

    /**
     * 徽章级别（铜/银/金/钻石）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "level", length = 20)
    private BadgeLevel level;

    /**
     * 徽章图标URL
     */
    @Column(name = "icon_url")
    private String iconUrl;

    /**
     * 奖励积分
     */
    @Column(name = "reward_points")
    private Integer rewardPoints = 0;

    /**
     * 获得条件描述
     */
    @Column(name = "condition_description", columnDefinition = "TEXT")
    private String conditionDescription;

    /**
     * 获得所需的等级
     */
    @Column(name = "required_level")
    private Integer requiredLevel;

    /**
     * 是否稀有徽章
     */
    @Column(name = "is_rare")
    private Boolean isRare = false;

    /**
     * 是否激活
     */
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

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
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * 徽章类别
     */
    public enum BadgeCategory {
        HEALTH,      // 健康管理
        EXERCISE,    // 运动健身
        DIET,        // 饮食管理
        MEDICATION,  // 用药管理
        EXAMINATION, // 检查检验
        CHECK_IN,    // 签到
        ACHIEVEMENT, // 成就
        SPECIAL      // 特别徽章
    }

    /**
     * 徽章级别
     */
    public enum BadgeLevel {
        BRONZE,   // 铜
        SILVER,   // 银
        GOLD,     // 金
        DIAMOND,  // 钻石
        LEGENDARY // 传说
    }
}
