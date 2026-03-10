package com.health.support.metadata.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 元数据表实体 - 管理数据库表结构定义
 */
@Data
@Entity
@Table(name = "sys_metadata_table")
@EntityListeners(AuditingEntityListener.class)
public class MetadataTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "table_name", nullable = false, length = 100)
    private String tableName;

    @Column(name = "table_code", unique = true, nullable = false, length = 100)
    private String tableCode;

    @Column(name = "table_comment", length = 200)
    private String tableComment;

    @Column(name = "module_code", length = 50)
    private String moduleCode;

    @Column(name = "db_table_name", length = 100)
    private String dbTableName;

    @Column(length = 20)
    private String status = "draft"; // draft, published, archived

    @Column(length = 20)
    private String version = "1.0.0";

    @Column(name = "is_logical")
    private Boolean isLogical = true;

    @Column(name = "parent_table_id")
    private Long parentTableId;

    @JdbcTypeCode(SqlTypes.JSON)
    private String extendsConfig = "{}";

    @JdbcTypeCode(SqlTypes.JSON)
    private String displayConfig = "{}";

    @JdbcTypeCode(SqlTypes.JSON)
    private String permissionConfig = "{}";

    @Column(name = "created_by", length = 50)
    private String createdBy;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "published_by", length = 50)
    private String publishedBy;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @OneToMany(mappedBy = "metadataTable", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MetadataField> fields = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();
        // Set default JSONB values if null
        if (extendsConfig == null) {
            extendsConfig = "{}";
        }
        if (displayConfig == null) {
            displayConfig = "{}";
        }
        if (permissionConfig == null) {
            permissionConfig = "{}";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
