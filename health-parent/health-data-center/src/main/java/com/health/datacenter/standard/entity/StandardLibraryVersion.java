package com.health.datacenter.standard.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.LocalDate;

/**
 * 标准库版本管理实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "standard_library_version")
@Comment("标准库版本管理表")
public class StandardLibraryVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version_code", nullable = false, unique = true, length = 50)
    @Comment("版本编码")
    private String versionCode;

    @Column(name = "version_name", length = 200)
    @Comment("版本名称")
    private String versionName;

    @Column(name = "release_date", nullable = false)
    @Comment("发布日期")
    private LocalDate releaseDate;

    @Column(name = "description", columnDefinition = "TEXT")
    @Comment("版本说明")
    private String description;

    @Column(name = "data_count")
    @Comment("数据总条数")
    private Integer dataCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    @Comment("状态: DRAFT/PUBLISHED/DEPRECATED")
    private VersionStatus status = VersionStatus.DRAFT;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();

    @Column(name = "created_by", length = 100)
    @Comment("创建人")
    private String createdBy;

    @Column(name = "updated_at")
    @Comment("更新时间")
    private java.time.LocalDateTime updatedAt = java.time.LocalDateTime.now();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = java.time.LocalDateTime.now();
    }

    /**
     * 版本状态枚举
     */
    public enum VersionStatus {
        DRAFT,       // 草稿
        PUBLISHED,   // 已发布
        DEPRECATED   // 已废弃
    }
}
