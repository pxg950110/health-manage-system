package com.health.support.guideline.entity;

import com.health.support.guideline.enums.GuidelineStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 指南版本实体
 * <p>
 * 用于存储指南文件的版本历史记录，支持指南的版本管理和回滚功能。
 * 每次指南发布或重大修改时创建新的版本记录。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sys_guideline_version", indexes = {
    @Index(name = "idx_version_document_id", columnList = "document_id"),
    @Index(name = "idx_version_version", columnList = "version"),
    @Index(name = "idx_version_status", columnList = "status")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_doc_version", columnNames = {"document_id", "version"})
})
@EntityListeners(AuditingEntityListener.class)
public class GuidelineVersion {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 所属文档ID
     */
    @Column(name = "document_id", nullable = false)
    private Long documentId;

    /**
     * 版本号
     */
    @Column(name = "version", nullable = false, length = 32)
    private String version;

    /**
     * 内容快照
     */
    @Column(name = "content", columnDefinition = "LONGTEXT")
    private String content;

    /**
     * 变更说明
     */
    @Column(name = "change_log", columnDefinition = "TEXT")
    private String changeLog;

    /**
     * 状态：DRAFT/REVIEWING/PUBLISHED/ARCHIVED
     */
    @Column(name = "status", length = 16)
    @Enumerated(EnumType.STRING)
    private GuidelineStatus status = GuidelineStatus.DRAFT;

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
     * 实体持久化前的回调方法
     */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
