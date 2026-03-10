package com.health.support.gamification.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户徽章实体
 */
@Data
@Entity
@Table(name = "user_badges", indexes = {
        @Index(name = "idx_patient_id", columnList = "patient_id"),
        @Index(name = "idx_badge_id", columnList = "badge_id"),
        @Index(name = "idx_earned_at", columnList = "earned_at")
})
public class UserBadge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 患者ID
     */
    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    /**
     * 徽章ID
     */
    @Column(name = "badge_id", nullable = false)
    private Long badgeId;

    /**
     * 获得时间
     */
    @Column(name = "earned_at", nullable = false)
    private LocalDateTime earnedAt;

    /**
     * 进度（对于可重复获得的徽章）
     */
    @Column(name = "progress")
    private Integer progress = 0;

    /**
     * 是否展示
     */
    @Column(name = "is_displayed", nullable = false)
    private Boolean isDisplayed = true;

    /**
     * 展示顺序
     */
    @Column(name = "display_order")
    private Integer displayOrder = 0;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (earnedAt == null) {
            earnedAt = LocalDateTime.now();
        }
    }
}
