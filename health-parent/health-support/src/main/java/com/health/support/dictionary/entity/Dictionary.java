package com.health.support.dictionary.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * 数据字典实体 - 字典主表
 */
@Data
@Entity
@Table(name = "sys_dictionary")
public class Dictionary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 64)
    private String code;

    @Column(name = "name", nullable = false, length = 128)
    private String name;

    @Column(name = "type", nullable = false, length = 32)
    private String type; // STANDARD, BUSINESS, DISEASE, CUSTOM

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "parent_code", length = 64)
    private String parentCode;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "status", length = 16)
    private String status = "DRAFT"; // DRAFT, PUBLISHED, DEPRECATED

    @Column(name = "current_version", length = 32)
    private String currentVersion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "settings", columnDefinition = "json")
    private String settings;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_by", length = 64)
    private String createdBy;

    @Column(name = "updated_by", length = 64)
    private String updatedBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "DRAFT";
        }
        if (settings == null) {
            settings = "{}";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * 字典类型枚举
     */
    public enum DictionaryType {
        STANDARD("STANDARD", "标准字典"),
        BUSINESS("BUSINESS", "业务字典"),
        DISEASE("DISEASE", "专病字典"),
        CUSTOM("CUSTOM", "自定义字典");

        private final String code;
        private final String description;

        DictionaryType(String code, String description) {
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

    /**
     * 字典状态枚举
     */
    public enum DictionaryStatus {
        DRAFT("DRAFT", "草稿"),
        PUBLISHED("PUBLISHED", "已发布"),
        DEPRECATED("DEPRECATED", "已废弃");

        private final String code;
        private final String description;

        DictionaryStatus(String code, String description) {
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
