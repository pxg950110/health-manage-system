package com.health.support.gamification.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户任务进度实体
 */
@Data
@Entity
@Table(name = "user_tasks", indexes = {
        @Index(name = "idx_patient_id", columnList = "patient_id"),
        @Index(name = "idx_task_id", columnList = "task_id"),
        @Index(name = "idx_task_date", columnList = "task_date"),
        @Index(name = "idx_status", columnList = "status")
})
public class UserTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 患者ID
     */
    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    /**
     * 任务ID
     */
    @Column(name = "task_id", nullable = false)
    private Long taskId;

    /**
     * 任务日期
     */
    @Column(name = "task_date", nullable = false)
    private LocalDate taskDate;

    /**
     * 当前进度值
     */
    @Column(name = "current_value", nullable = false)
    private Integer currentValue = 0;

    /**
     * 任务状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TaskStatus status;

    /**
     * 完成时间
     */
    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    /**
     * 领取奖励时间
     */
    @Column(name = "claimed_at")
    private LocalDateTime claimedAt;

    /**
     * 是否已领取奖励
     */
    @Column(name = "is_claimed", nullable = false)
    private Boolean isClaimed = false;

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
            status = TaskStatus.IN_PROGRESS;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * 任务状态
     */
    public enum TaskStatus {
        NOT_STARTED,  // 未开始
        IN_PROGRESS,  // 进行中
        COMPLETED,    // 已完成
        CLAIMED,      // 已领取
        EXPIRED       // 已过期
    }
}
