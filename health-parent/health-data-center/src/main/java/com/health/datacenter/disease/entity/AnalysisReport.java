package com.health.datacenter.disease.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 分析报告实体
 * 存储分析任务生成的报告
 */
@Data
@Entity
@Table(name = "analysis_report", indexes = {
    @Index(name = "idx_report_task", columnList = "task_id"),
    @Index(name = "idx_report_type", columnList = "report_type"),
    @Index(name = "idx_report_status", columnList = "status"),
    @Index(name = "idx_report_created", columnList = "created_at")
})
public class AnalysisReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 分析任务ID
     */
    @Column(name = "task_id", nullable = false)
    private Long taskId;

    /**
     * 报告名称
     */
    @Column(name = "report_name", nullable = false, length = 100)
    private String reportName;

    /**
     * 报告类型：statistical/research/quality/cohort
     */
    @Column(name = "report_type", length = 30)
    private String reportType;

    /**
     * 报告内容（JSON格式）
     */
    @Column(name = "content_json", columnDefinition = "TEXT")
    private String contentJson;

    /**
     * 图表数据（JSON数组）
     */
    @Column(name = "charts", columnDefinition = "TEXT")
    private String charts;

    /**
     * 报告摘要
     */
    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;

    /**
     * 研究结论
     */
    @Column(name = "conclusions", columnDefinition = "TEXT")
    private String conclusions;

    /**
     * 建议措施
     */
    @Column(name = "recommendations", columnDefinition = "TEXT")
    private String recommendations;

    /**
     * 状态：draft/published/archived
     */
    @Column(name = "status", length = 20)
    private String status = "draft";

    /**
     * 版本号
     */
    @Column(name = "version", length = 20)
    private String version = "1.0";

    /**
     * 生成时间
     */
    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    /**
     * 生成人/系统ID
     */
    @Column(name = "generated_by")
    private Long generatedBy;

    /**
     * 审核人ID
     */
    @Column(name = "reviewed_by")
    private Long reviewedBy;

    /**
     * 审核时间
     */
    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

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
        if (status == null) status = "draft";
        if (version == null) version = "1.0";
        if (generatedAt == null) generatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
