package com.health.datacenter.disease.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 研究论文实体
 * 存储AI生成的论文内容
 */
@Data
@Entity
@Table(name = "research_paper", indexes = {
    @Index(name = "idx_paper_disease", columnList = "disease_id"),
    @Index(name = "idx_paper_type", columnList = "paper_type"),
    @Index(name = "idx_paper_status", columnList = "status"),
    @Index(name = "idx_paper_ai", columnList = "ai_generated")
})
public class ResearchPaper {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 论文标题
     */
    @Column(name = "paper_title", nullable = false, length = 200)
    private String paperTitle;

    /**
     * 专病ID
     */
    @Column(name = "disease_id")
    private Long diseaseId;

    /**
     * 关联分析报告ID
     */
    @Column(name = "report_id")
    private Long reportId;

    /**
     * 论文类型：original/review/case/letter/conference
     */
    @Column(name = "paper_type", length = 30)
    private String paperType;

    /**
     * 摘要
     */
    @Column(name = "abstract_content", columnDefinition = "TEXT")
    private String abstractContent;

    /**
     * 关键词（JSON数组）
     */
    @Column(name = "keywords", columnDefinition = "TEXT")
    private String keywords;

    /**
     * 引言
     */
    @Column(name = "introduction", columnDefinition = "TEXT")
    private String introduction;

    /**
     * 方法
     */
    @Column(name = "methods", columnDefinition = "TEXT")
    private String methods;

    /**
     * 结果
     */
    @Column(name = "results", columnDefinition = "TEXT")
    private String results;

    /**
     * 讨论
     */
    @Column(name = "discussion", columnDefinition = "TEXT")
    private String discussion;

    /**
     * 结论
     */
    @Column(name = "conclusion", columnDefinition = "TEXT")
    private String conclusion;

    /**
     * 参考文献（JSON数组）
     */
    @Column(name = "references", columnDefinition = "TEXT")
    private String references;

    /**
     * 表格数据（JSON数组）
     */
    @Column(name = "tables", columnDefinition = "TEXT")
    private String tables;

    /**
     * 图片数据（JSON数组）
     */
    @Column(name = "figures", columnDefinition = "TEXT")
    private String figures;

    /**
     * 致谢
     */
    @Column(name = "acknowledgements", columnDefinition = "TEXT")
    private String acknowledgements;

    /**
     * 作者列表（JSON数组）
     */
    @Column(name = "authors", columnDefinition = "TEXT")
    private String authors;

    /**
     * 通讯作者
     */
    @Column(name = "corresponding_author", length = 100)
    private String correspondingAuthor;

    /**
     * 状态：draft/reviewing/revised/completed/published
     */
    @Column(name = "status", length = 20)
    private String status = "draft";

    /**
     * 是否AI生成
     */
    @Column(name = "ai_generated")
    private Boolean aiGenerated = false;

    /**
     * AI模型版本
     */
    @Column(name = "ai_model_version", length = 50)
    private String aiModelVersion;

    /**
     * 字数统计
     */
    @Column(name = "word_count")
    private Integer wordCount;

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
        if (status == null) status = "draft";
        if (aiGenerated == null) aiGenerated = false;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
