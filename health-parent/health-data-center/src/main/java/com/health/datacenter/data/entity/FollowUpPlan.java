package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 随访计划实体
 */
@Data
@Entity
@Table(name = "follow_up_plans")
public class FollowUpPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id")
    private Long patientId;

    @Column(name = "disease_id")
    private Long diseaseId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "chronic_record_id")
    private Long chronicRecordId;

    @Column(name = "plan_name", length = 100)
    private String planName;

    @Column(name = "plan_type", length = 50)
    private String planType;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @Column(name = "frequency")
    private Integer frequency;

    @Column(name = "frequency_days")
    private Integer frequencyDays;

    @Column(name = "status", length = 20)
    private String status = "ACTIVE";

    @Column(name = "suspend_reason", length = 500)
    private String suspendReason;

    @Column(name = "completed_time")
    private LocalDateTime completedTime;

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
