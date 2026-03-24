package com.health.datacenter.disease.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 分析任务实体
 * 定义统计分析、机器学习等分析任务
 */
@Data
@Entity
@Table(name = "analysis_task", indexes = {
    @Index(name = "idx_task_disease", columnList = "disease_id"),
    @Index(name = "idx_task_status", columnList = "status"),
    @Index(name = "idx_task_type", columnList = "analysis_type"),
    @Index(name = "idx_task_created", columnList = "created_at")
})
public class AnalysisTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 任务名称
     */
    @Column(name = "task_name", nullable = false, length = 100)
    private String taskName;

    /**
     * 任务编码
     */
    @Column(name = "task_code", unique = true, length = 50)
    private String taskCode;

    /**
     * 专病ID
     */
    @Column(name = "disease_id")
    private Long diseaseId;

    /**
     * 分析类型：statistical/ml/dl/cohort
     */
    @Column(name = "analysis_type", length = 50)
    private String analysisType;

    /**
     * 涉及指标（JSON数组）
     */
    @Column(name = "indicator_ids", columnDefinition = "TEXT")
    private String indicatorIds;

    /**
     * 患者筛选条件（JSON格式）
     */
    @Column(name = "patient_criteria", columnDefinition = "TEXT")
    private String patientCriteria;

    /**
     * 时间范围
     */
    @Column(name = "time_range", length = 50)
    private String timeRange;

    /**
     * 分析配置（JSON格式）
     */
    @Column(name = "config_json", columnDefinition = "TEXT")
    private String configJson;

    /**
     * 状态：pending/running/completed/failed/cancelled
     */
    @Column(name = "status", length = 20)
    private String status = "pending";

    /**
     * 进度百分比
     */
    @Column(name = "progress")
    private Integer progress;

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
     * 错误信息
     */
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    /**
     * 结果摘要
     */
    @Column(name = "result_summary", columnDefinition = "TEXT")
    private String resultSummary;

    /**
     * 创建人ID
     */
    @Column(name = "created_by")
    private Long createdBy;

    /**
     * 创建时间
     */
    @Column(name = "created_at", updatable = false)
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
        if (status == null) status = "pending";
        if (progress == null) progress = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
