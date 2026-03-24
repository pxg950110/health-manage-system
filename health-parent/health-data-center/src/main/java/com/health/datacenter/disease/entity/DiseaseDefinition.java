package com.health.datacenter.disease.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 专病定义实体
 * 定义专病类型、纳入标准、排除标准等
 */
@Data
@Entity
@Table(name = "disease_definition", indexes = {
    @Index(name = "idx_disease_code", columnList = "disease_code", unique = true),
    @Index(name = "idx_disease_category", columnList = "category"),
    @Index(name = "idx_disease_status", columnList = "status")
})
public class DiseaseDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 专病编码（唯一标识）
     */
    @Column(name = "disease_code", unique = true, nullable = false, length = 50)
    private String diseaseCode;

    /**
     * 专病名称
     */
    @Column(name = "disease_name", nullable = false, length = 100)
    private String diseaseName;

    /**
     * 关联ICD-10编码（JSON数组）
     */
    @Column(name = "icd10_codes", columnDefinition = "TEXT")
    private String icd10Codes;

    /**
     * 疾病分类：慢性病/急性病/遗传病/传染病
     */
    @Column(name = "category", length = 50)
    private String category;

    /**
     * 疾病描述
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 纳入标准（JSON格式）
     */
    @Column(name = "inclusion_criteria", columnDefinition = "TEXT")
    private String inclusionCriteria;

    /**
     * 排除标准（JSON格式）
     */
    @Column(name = "exclusion_criteria", columnDefinition = "TEXT")
    private String exclusionCriteria;

    /**
     * 数据采集模板（JSON格式）
     */
    @Column(name = "data_collection_template", columnDefinition = "TEXT")
    private String dataCollectionTemplate;

    /**
     * 随访计划模板（JSON格式）
     */
    @Column(name = "follow_up_template", columnDefinition = "TEXT")
    private String followUpTemplate;

    /**
     * 状态：active/inactive
     */
    @Column(name = "status", length = 20)
    private String status = "active";

    /**
     * 创建人ID
     */
    @Column(name = "created_by")
    private Long createdBy;

    /**
     * 创建时间
     */
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) status = "active";
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
