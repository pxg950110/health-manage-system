package com.health.support.dictionary.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据字典版本实体 - 字典版本表
 */
@Data
@Entity
@Table(name = "sys_dictionary_version", indexes = {
    @Index(name = "idx_dict_version_code", columnList = "dictionary_code"),
    @Index(name = "idx_dict_version_status", columnList = "status")
})
public class DictionaryVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dictionary_code", nullable = false, length = 64)
    private String dictionaryCode;

    @Column(name = "version", nullable = false, length = 32)
    private String version;

    @Column(name = "status", length = 16)
    private String status = "DRAFT"; // DRAFT, PUBLISHED, DEPRECATED

    @Column(name = "change_log", columnDefinition = "TEXT")
    private String changeLog;

    @Column(name = "snapshot_url", length = 512)
    private String snapshotUrl;

    @Column(name = "checksum", length = 64)
    private String checksum;

    @Column(name = "entry_count")
    private Integer entryCount;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "published_by", length = 64)
    private String publishedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = "DRAFT";
        }
    }

    /**
     * 版本状态枚举
     */
    public enum VersionStatus {
        DRAFT("DRAFT", "草稿"),
        PUBLISHED("PUBLISHED", "已发布"),
        DEPRECATED("DEPRECATED", "已废弃");

        private final String code;
        private final String description;

        VersionStatus(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }
    }
}
