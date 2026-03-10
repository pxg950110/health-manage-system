package com.health.support.gamification.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户积分实体
 */
@Data
@Entity
@Table(name = "user_points", indexes = {
        @Index(name = "idx_patient_id", columnList = "patient_id"),
        @Index(name = "idx_total_points", columnList = "total_points")
})
public class UserPoints {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 患者ID
     */
    @Column(name = "patient_id", nullable = false, unique = true)
    private Long patientId;

    /**
     * 总积分
     */
    @Column(name = "total_points", nullable = false)
    private Integer totalPoints = 0;

    /**
     * 当前可用积分
     */
    @Column(name = "available_points", nullable = false)
    private Integer availablePoints = 0;

    /**
     * 已使用积分
     */
    @Column(name = "used_points", nullable = false)
    private Integer usedPoints = 0;

    /**
     * 当前等级
     */
    @Column(name = "current_level", nullable = false)
    private Integer currentLevel = 1;

    /**
     * 当前等级经验值
     */
    @Column(name = "current_exp", nullable = false)
    private Integer currentExp = 0;

    /**
     * 升级所需经验值
     */
    @Column(name = "next_level_exp", nullable = false)
    private Integer nextLevelExp = 100;

    /**
     * 连续签到天数
     */
    @Column(name = "consecutive_days", nullable = false)
    private Integer consecutiveDays = 0;

    /**
     * 最后签到日期
     */
    @Column(name = "last_check_in_date")
    private LocalDateTime lastCheckInDate;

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
}
