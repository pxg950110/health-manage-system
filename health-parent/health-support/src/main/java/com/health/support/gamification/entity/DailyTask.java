package com.health.support.gamification.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 每日任务实体
 */
@Data
@Entity
@Table(name = "daily_tasks", indexes = {
        @Index(name = "idx_category", columnList = "category"),
        @Index(name = "idx_is_active", columnList = "is_active")
})
public class DailyTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 任务编码
     */
    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    /**
     * 任务名称
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * 任务描述
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 任务类别
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private TaskCategory category;

    /**
     * 任务类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private TaskType type;

    /**
     * 目标值
     */
    @Column(name = "target_value", nullable = false)
    private Integer targetValue;

    /**
     * 目标单位（步数/次数/天数等）
     */
    @Column(name = "unit", length = 20)
    private String unit;

    /**
     * 奖励积分
     */
    @Column(name = "reward_points", nullable = false)
    private Integer rewardPoints;

    /**
     * 奖励经验值
     */
    @Column(name = "reward_exp")
    private Integer rewardExp = 10;

    /**
     * 任务图标URL
     */
    @Column(name = "icon_url")
    private String iconUrl;

    /**
     * 是否每日刷新
     */
    @Column(name = "is_daily", nullable = false)
    private Boolean isDaily = true;

    /**
     * 刷新时间（每天0点）
     */
    @Column(name = "refresh_time")
    private String refreshTime = "00:00";

    /**
     * 开始时间
     */
    @Column(name = "start_time")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @Column(name = "end_time")
    private LocalDateTime endTime;

    /**
     * 是否激活
     */
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    /**
     * 排序顺序
     */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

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
     * 任务类别
     */
    public enum TaskCategory {
        HEALTH,      // 健康数据
        EXERCISE,    // 运动健身
        DIET,        // 饮食管理
        MEDICATION,  // 用药管理
        EXAMINATION, // 检查检验
        SOCIAL,      // 社交互动
        LEARNING     // 健康学习
    }

    /**
     * 任务类型
     */
    public enum TaskType {
        STEP_COUNT,        // 步数统计
        DATA_RECORD,       // 数据记录
        MEDICATION_TAKEN,  // 用药打卡
        CHECK_IN,          // 签到
        EXERCISE_MINUTES,  // 运动时长
        CALORIE_BURN,      // 消耗卡路里
        BLOOD_PRESSURE,    // 血压测量
        BLOOD_GLUCOSE,     // 血糖测量
        WEIGHT_RECORD,     // 体重记录
        LEARNING_COMPLETE, // 学习完成
        SOCIAL_SHARE       // 分享互动
    }
}
