package com.health.support.guideline.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 指南文档实体 - 管理临床指南、操作手册、政策文件等
 *
 * <p>文档状态流转: DRAFT -> REVIEWING -> PUBLISHED -> ARCHIVED</p>
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
@Data
@Entity
@Table(name = "sys_guideline_document")
@EntityListeners(AuditingEntityListener.class)
public class GuidelineDocument {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 文档标题
     */
    @Column(nullable = false, length = 256)
    private String title;

    /**
     * 文档类型
     * CLINICAL_GUIDELINE - 临床指南
     * OPERATION_MANUAL - 操作手册
     * POLICY - 政策文件
     */
    @Column(nullable = false, length = 32)
    private String type;

    /**
     * 分类
     */
    @Column(length = 64)
    private String category;

    /**
     * 子分类
     */
    @Column(name = "sub_category", length = 64)
    private String subCategory;

    /**
     * 文档内容(Markdown格式)
     */
    @Column(columnDefinition = "LONGTEXT")
    private String content;

    /**
     * 关联专病代码列表(JSON数组)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "related_diseases")
    private String relatedDiseases;

    /**
     * 当前版本号
     */
    @Column(name = "current_version", length = 32)
    private String currentVersion = "1.0.0";

    /**
     * 文档状态
     * DRAFT - 草稿
     * REVIEWING - 审核中
     * PUBLISHED - 已发布
     * ARCHIVED - 已归档
     */
    @Column(length = 16)
    private String status = "DRAFT";

    /**
     * 作者
     */
    @Column(length = 64)
    private String author;

    /**
     * 审核人
     */
    @Column(length = 64)
    private String reviewer;

    /**
     * 审核时间
     */
    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    /**
     * 发布时间
     */
    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    /**
     * 租户ID(多租户支持)
     */
    @Column(name = "tenant_id")
    private Long tenantId;

    /**
     * 是否逻辑删除
     */
    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    /**
     * 创建人
     */
    @Column(name = "created_by", length = 64)
    private String createdBy;

    /**
     * 创建时间
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新人
     */
    @Column(name = "updated_by", length = 64)
    private String updatedBy;

    /**
     * 更新时间
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 实体持久化前的回调
     */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
        if (currentVersion == null) {
            currentVersion = "1.0.0";
        }
        if (status == null) {
            status = "DRAFT";
        }
        if (isDeleted == null) {
            isDeleted = false;
        }
    }

    /**
     * 实体更新前的回调
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
