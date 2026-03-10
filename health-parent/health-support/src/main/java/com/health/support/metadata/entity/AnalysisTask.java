package com.health.support.metadata.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 分析任务实体
 */
@Data
@Entity
@Table(name = "analysis_task", indexes = {
    @Index(name = "idx_analysis_task_disease_id", columnList = "disease_id"),
    @Index(name = "idx_analysis_task_status", columnList = "status"),
    @Index(name = "idx_analysis_task_created_by", columnList = "created_by")
})
@EntityListeners(AuditingEntityListener.class)
public class AnalysisTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_name", nullable = false, length = 100)
    private String taskName;

    @Column(name = "disease_id")
    private Long diseaseId;

    @Column(name = "analysis_type", length = 50)
    private String analysisType; // statistical, ml, dl

    @Column(name = "indicator_ids", columnDefinition = "TEXT")
    private String indicatorIds;

    @Column(name = "patient_criteria", columnDefinition = "TEXT")
    private String patientCriteria;

    @Column(name = "time_range", length = 50)
    private String timeRange;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "config_json", columnDefinition = "TEXT")
    private String configJson;

    @Column(name = "status", length = 20)
    private String status = "pending"; // pending, running, completed, failed

    @Column(name = "progress")
    private Integer progress = 0;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "result_json")
    private String resultJson;

    @Column(name = "created_by")
    private Long createdBy;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disease_id", insertable = false, updatable = false)
    private DiseaseDefinition diseaseDefinition;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = "pending";
        }
        if (progress == null) {
            progress = 0;
        }
    }
}
