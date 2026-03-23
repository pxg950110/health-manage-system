package com.health.usercenter.management.entity;

import com.health.usercenter.management.dto.merge.MergeHistoryDTO;
import com.health.usercenter.management.dto.merge.MergeStrategy;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 患者合并日志实体
 */
@Entity
@Table(name = "patient_merge_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientMergeLog {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 主患者ID
     */
    @Column(name = "master_patient_id", nullable = false)
    private Long masterPatientId;

    /**
     * 被合并患者ID列表（JSON格式）
     */
    @Column(name = "merged_patient_ids", columnDefinition = "JSON")
    private String mergedPatientIdsJson;

    /**
     * 合并原因
     */
    @Column(name = "merge_reason", columnDefinition = "TEXT")
    private String mergeReason;

    /**
     * 合并策略
     */
    @Column(name = "merge_strategy", length = 30)
    private String mergeStrategy;

    /**
     * 受影响的关联记录（JSON格式）
     */
    @Column(name = "affected_records", columnDefinition = "JSON")
    private String affectedRecordsJson;

    /**
     * 合并前的患者快照（JSON格式）
     */
    @Column(name = "snapshot_before", columnDefinition = "JSONB")
    private String snapshotBefore;

    /**
     * 操作人
     */
    @Column(name = "merged_by")
    private Long mergedBy;

    /**
     * 合并时间
     */
    @Column(name = "merged_at")
    private LocalDateTime mergedAt;

    /**
     * 是否已回滚
     */
    @Column(name = "is_rolled_back")
    private Boolean isRolledBack = false;

    /**
     * 回滚时间
     */
    @Column(name = "rollback_time")
    private LocalDateTime rollbackTime;

    /**
     * 回滚人
     */
    @Column(name = "rolled_back_by")
    private Long rolledBackBy;

    /**
     * 回滚原因
     */
    @Column(name = "rollback_reason", columnDefinition = "TEXT")
    private String rollbackReason;

    @PrePersist
    protected void onCreate() {
        if (mergedAt == null) {
            mergedAt = LocalDateTime.now();
        }
    }

    /**
     * 转换为DTO
     */
    public MergeHistoryDTO toDTO(Patient masterPatient, List<Patient> mergedPatients) {
        return MergeHistoryDTO.builder()
                .id(id)
                .masterPatientId(masterPatientId)
                .masterPatientName(masterPatient != null ? masterPatient.getName() : null)
                .mergedPatientIds(parsePatientIds())
                .mergedPatientNames(mergedPatients.stream().map(Patient::getName).toList())
                .mergeReason(mergeReason)
                .strategy(MergeStrategy.valueOf(mergeStrategy))
                .mergedAt(mergedAt)
                .canRollback(canRollback())
                .rollbackDeadline(calculateRollbackDeadline())
                .build();
    }

    /**
     * 解析患者ID列表
     */
    public List<Long> parsePatientIds() {
        if (mergedPatientIdsJson == null || mergedPatientIdsJson.isEmpty()) {
            return List.of();
        }
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(mergedPatientIdsJson, new com.fasterxml.jackson.core.type.TypeReference<List<Long>>() {});
        } catch (Exception e) {
            return List.of();
        }
    }

    /**
     * 检查是否可以回滚
     */
    public boolean canRollback() {
        if (Boolean.TRUE.equals(isRolledBack)) {
            return false;
        }
        // 7天内可以回滚
        return mergedAt != null && mergedAt.plusDays(7).isAfter(LocalDateTime.now());
    }

    /**
     * 计算回滚截止时间
     */
    private LocalDateTime calculateRollbackDeadline() {
        return mergedAt != null ? mergedAt.plusDays(7) : null;
    }
}
