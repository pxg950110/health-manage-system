package com.health.datacenter.disease.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 指标定义实体
 * 定义专病相关的监测指标
 */
@Data
@Entity
@Table(name = "indicator_definition", indexes = {
    @Index(name = "idx_indicator_code", columnList = "indicator_code", unique = true),
    @Index(name = "idx_indicator_disease", columnList = "disease_id"),
    @Index(name = "idx_indicator_type", columnList = "indicator_type"),
    @Index(name = "idx_indicator_category", columnList = "category")
})
public class IndicatorDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 指标编码
     */
    @Column(name = "indicator_code", unique = true, nullable = false, length = 50)
    private String indicatorCode;

    /**
     * 指标名称
     */
    @Column(name = "indicator_name", nullable = false, length = 100)
    private String indicatorName;

    /**
     * 指标类型：basic/compound/derived/quality
     */
    @Column(name = "indicator_type", length = 30)
    private String indicatorType;

    /**
     * 关联专病ID
     */
    @Column(name = "disease_id")
    private Long diseaseId;

    /**
     * 数据来源配置（JSON格式）
     */
    @Column(name = "data_source", columnDefinition = "TEXT")
    private String dataSource;

    /**
     * 计算公式
     */
    @Column(name = "calculation_formula", columnDefinition = "TEXT")
    private String calculationFormula;

    /**
     * 单位
     */
    @Column(name = "unit", length = 20)
    private String unit;

    /**
     * 参考范围（JSON格式）
     */
    @Column(name = "reference_range", columnDefinition = "TEXT")
    private String referenceRange;

    /**
     * 指标说明
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 指标分类
     */
    @Column(name = "category", length = 50)
    private String category;

    /**
     * 数据类型：numeric/string/date/boolean
     */
    @Column(name = "data_type", length = 20)
    private String dataType;

    /**
     * 采集频率：daily/weekly/monthly/quarterly/yearly
     */
    @Column(name = "collection_frequency", length = 20)
    private String collectionFrequency;

    /**
     * 预警阈值配置（JSON格式）
     */
    @Column(name = "alert_threshold", columnDefinition = "TEXT")
    private String alertThreshold;

    /**
     * 状态：active/inactive
     */
    @Column(name = "status", length = 20)
    private String status = "active";

    /**
     * 排序号
     */
    @Column(name = "sort_order")
    private Integer sortOrder;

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
