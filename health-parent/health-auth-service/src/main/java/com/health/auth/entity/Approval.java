package com.health.auth.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 审批实体
 */
@Data
@Entity
@Table(name = "approvals", indexes = {
    @Index(name = "idx_approval_status", columnList = "status"),
    @Index(name = "idx_approval_requester", columnList = "requester_id"),
    @Index(name = "idx_approval_created", columnList = "created_at")
})
public class Approval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 审批类型
     */
    @Column(nullable = false, length = 50)
    private String type;

    /**
     * 目标ID
     */
    @Column(name = "target_id", nullable = false)
    private Long targetId;

    /**
     * 目标类型
     */
    @Column(name = "target_type", nullable = false, length = 50)
    private String targetType;

    /**
     * 申请人ID
     */
    @Column(name = "requester_id", nullable = false)
    private Long requesterId;

    /**
     * 审批人ID
     */
    @Column(name = "approver_id")
    private Long approverId;

    /**
     * 审批状态：PENDING, APPROVED, REJECTED, CANCELLED
     */
    @Column(nullable = false, length = 20)
    private String status;

    /**
     * 审批意见
     */
    @Column(columnDefinition = "TEXT")
    private String comment;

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
