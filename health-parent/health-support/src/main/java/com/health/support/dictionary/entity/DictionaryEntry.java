package com.health.support.dictionary.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * 数据字典条目实体 - 字典条目表
 */
@Data
@Entity
@Table(name = "sys_dictionary_entry", indexes = {
    @Index(name = "idx_dictionary_code", columnList = "dictionary_code"),
    @Index(name = "idx_version", columnList = "version"),
    @Index(name = "idx_parent_code", columnList = "parent_code"),
    @Index(name = "idx_entry_enabled", columnList = "is_enabled")
})
public class DictionaryEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dictionary_code", nullable = false, length = 64)
    private String dictionaryCode;

    @Column(name = "code", nullable = false, length = 128)
    private String code;

    @Column(name = "name", nullable = false, length = 256)
    private String name;

    @Column(name = "parent_code", length = 128)
    private String parentCode;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @Column(name = "is_enabled")
    private Boolean isEnabled = true;

    @Column(name = "is_standard")
    private Boolean isStandard = false;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "attributes", columnDefinition = "json")
    private String attributes;

    @Column(name = "version", nullable = false, length = 32)
    private String version;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (sortOrder == null) {
            sortOrder = 0;
        }
        if (isEnabled == null) {
            isEnabled = true;
        }
        if (isStandard == null) {
            isStandard = false;
        }
        if (attributes == null) {
            attributes = "{}";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
