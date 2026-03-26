package com.health.support.guideline.entity;

import com.health.support.guideline.enums.GuidelineStatus;
import com.health.support.guideline.enums.GuidelineType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 指南文档实体
 * <p>
 * 用于存储指南文件的基本信息，包括标题、类型、分类、内容、状态等。
 * 支持版本管理、审核流程和多租户隔离。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sys_guideline_document", indexes = {
    @Index(name = "idx_guideline_type", columnList = "type"),
    @Index(name = "idx_guideline_category", columnList = "category"),
    @Index(name = "idx_guideline_status", columnList = "status"),
    @Index(name = "idx_guideline_tenant_id", columnList = "tenant_id"),
    @Index(name = "idx_guideline_published_at", columnList = "published_at")
})
@EntityListeners(AuditingEntityListener.class)
public class GuidelineDocument {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 标题
     */
    @Column(name = "title", nullable = false, length = 256)
    private String title;

    /**
     * 类型：CLINICAL_GUIDELINE/OPERATION_MANUAL/POLICY
     */
    @Column(name = "type", nullable = false, length = 32)
    @Enumerated(EnumType.STRING)
    private GuidelineType type;

    /**
     * 分类
     */
    @Column(name = "category", length = 64)
    private String category;

    /**
     * 子分类
     */
    @Column(name = "sub_category", length = 64)
    private String subCategory;

    /**
     * 内容（Markdown格式）
     */
    @Column(name = "content", columnDefinition = "LONGTEXT")
    private String content;

    /**
     * 关联专病代码列表（JSON格式）
     */
    @Column(name = "related_diseases", columnDefinition = "JSON")
    private String relatedDiseases;

    /**
     * 当前版本号
     */
    @Column(name = "current_version", length = 32)
    private String currentVersion;

    /**
     * 状态：DRAFT/REVIEWING/PUBLISHED/ARCHIVED
     */
    @Column(name = "status", length = 16)
    @Enumerated(EnumType.STRING)
    private GuidelineStatus status = GuidelineStatus.DRAFT;

    /**
     * 作者
     */
    @Column(name = "author", length = 64)
    private String author;

    /**
     * 审核人
     */
    @Column(name = "reviewer", length = 64)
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
     * 租户ID，用于多租户隔离
     */
    @Column(name = "tenant_id")
    private Long tenantId;

    /**
     * 创建时间
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 创建人
     */
    @Column(name = "created_by", length = 64)
    private String createdBy;

    /**
     * 更新人
     */
    @Column(name = "updated_by", length = 64)
    private String updatedBy;

    /**
     * 实体持久化前的回调方法
     */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
    }

    /**
     * 实体更新前的回调方法
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
