package com.health.support.metadata.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 元数据关联关系实体 - 管理表之间的关联关系
 */
@Data
@Entity
@Table(name = "sys_metadata_relation")
public class MetadataRelation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "relation_name", nullable = false, length = 100)
    private String relationName;

    @Column(name = "relation_code", unique = true, nullable = false, length = 100)
    private String relationCode;

    @Column(name = "relation_type", nullable = false, length = 20)
    private String relationType; // one_to_one, one_to_many, many_to_many

    @Column(name = "source_table_id", nullable = false)
    private Long sourceTableId;

    @Column(name = "source_field_id")
    private Long sourceFieldId;

    @Column(name = "target_table_id", nullable = false)
    private Long targetTableId;

    @Column(name = "target_field_id")
    private Long targetFieldId;

    @Column(name = "join_table_id")
    private Long joinTableId;

    @Column(name = "cascade_type", length = 20)
    private String cascadeType; // none, persist, merge, remove, refresh

    @Column(name = "fetch_type", length = 20)
    private String fetchType = "lazy"; // lazy, eager

    @Column(name = "is_bidirectional")
    private Boolean isBidirectional = false;

    @Column(name = "mapped_by_field", length = 100)
    private String mappedByField;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_table_id", insertable = false, updatable = false)
    private MetadataTable sourceTable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_table_id", insertable = false, updatable = false)
    private MetadataTable targetTable;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
