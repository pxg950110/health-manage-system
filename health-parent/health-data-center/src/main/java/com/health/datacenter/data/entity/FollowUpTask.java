package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 随访任务实体
 */
@Data
@Entity
@Table(name = "follow_up_tasks")
public class FollowUpTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plan_id")
    private Long planId;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "task_name", length = 100)
    private String taskName;

    @Column(name = "task_content", columnDefinition = "TEXT")
    private String taskContent;

    @Column(name = "scheduled_date")
    private LocalDateTime scheduledDate;

    @Column(name = "completed_date")
    private LocalDateTime completedDate;

    @Column(name = "status", length = 20)
    private String status = "PENDING";

    @Column(name = "task_type", length = 50)
    private String taskType;

    @Column(name = "priority", length = 20)
    private String priority;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_time")
    private LocalDateTime createdTime;

    @Column(name = "updated_time")
    private LocalDateTime updatedTime;

    @PrePersist
    protected void onCreate() {
        createdTime = LocalDateTime.now();
        updatedTime = LocalDateTime.now();
    }
}
