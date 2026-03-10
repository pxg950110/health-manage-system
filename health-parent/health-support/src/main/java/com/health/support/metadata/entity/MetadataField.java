package com.health.support.metadata.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;

/**
 * 元数据字段实体 - 管理表的字段定义
 */
@Data
@Entity
@Table(name = "sys_metadata_field")
public class MetadataField {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "table_id", nullable = false)
    private Long tableId;

    @Column(name = "field_name", nullable = false, length = 100)
    private String fieldName;

    @Column(name = "field_code", nullable = false, length = 100)
    private String fieldCode;

    @Column(name = "field_type", nullable = false, length = 50)
    private String fieldType; // String, Integer, Decimal, DateTime, Boolean, Text, JSON

    @Column(name = "db_type", length = 50)
    private String dbType; // VARCHAR, INT, DECIMAL, DATETIME, TEXT, JSONB

    @Column(name = "db_length")
    private Integer dbLength;

    @Column(name = "decimal_scale")
    private Integer decimalScale;

    @Column(name = "is_nullable")
    private Boolean isNullable = true;

    @Column(name = "is_primary_key")
    private Boolean isPrimaryKey = false;

    @Column(name = "is_unique")
    private Boolean isUnique = false;

    @Column(name = "default_value", length = 500)
    private String defaultValue;

    @JdbcTypeCode(SqlTypes.JSON)
    private String validationRule = "{}";

    @JdbcTypeCode(SqlTypes.JSON)
    private String displayConfig = "{}";

    @Column(name = "input_type", length = 50)
    private String inputType; // input, select, checkbox, radio, date, upload

    @Column(name = "dict_type", length = 100)
    private String dictType;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @Column(name = "is_system")
    private Boolean isSystem = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", insertable = false, updatable = false)
    private MetadataTable metadataTable;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        // Set default JSONB values if null
        if (validationRule == null) {
            validationRule = "{}";
        }
        if (displayConfig == null) {
            displayConfig = "{}";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
