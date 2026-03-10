package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * EMPI合并日志实体类
 * <p>
 * 用于记录EMPI（企业级主患者索引）合并操作的历史记录，
 * 支持合并回滚功能。
 * </p>
 *
 * @author Health Management System
 * @since 1.0.0
 */
@Entity
@Table(name = "empi_merge_log")
@Data
public class EmpiMergeLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "master_empi_id", nullable = false)
    private Long masterEmpiId;
    @Column(name = "merged_empi_id", nullable = false)
    private Long mergedEmpiId;
    @Column(name = "merge_type", length = 20)
    private String mergeType;
    @Column(name = "merge_reason", columnDefinition = "TEXT")
    private String mergeReason;
    @Column(name = "merged_at")
    private LocalDateTime mergedAt;
    @Column(name = "merged_by")
    private Long mergedBy;
    @Column(name = "rollback_time")
    private LocalDateTime rollbackTime;
    @Column(name = "is_rolled_back")
    private Boolean isRolledBack = false;

    @PrePersist
    protected void onCreate() {
        mergedAt = LocalDateTime.now();
    }
}

