package com.health.support.guideline.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 指南文档版本实体 - 存储文档版本历史快照
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
@Data
@Entity
@Table(name = "sys_guideline_version")
@EntityListeners(AuditingEntityListener.class)
public class GuidelineVersion {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 文档ID
     */
    @Column(name = "document_id", nullable = false)
    private Long documentId;

    /**
     * 版本号
     */
    @Column(nullable = false, length = 32)
    private String version;

    /**
     * 内容快照(Markdown格式)
     */
    @Column(columnDefinition = "LONGTEXT")
    private String content;

    /**
     * 变更说明
     */
    @Column(name = "change_log")
    private String changeLog;

    /**
     * 版本状态
     * DRAFT - 草稿版本
     * PUBLISHED - 已发布版本
     * ARCHIVED - 已归档版本
     */
    @Column(length = 16)
    private String status = "DRAFT";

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
     * 实体持久化前的回调
     */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (status == null) {
            status = "DRAFT";
        }
    }
}
