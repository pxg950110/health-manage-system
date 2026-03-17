package com.health.usercenter.management.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 专病类型配置实体类
 * 用于定义和管理各类专病的标准配置信息
 */
@Entity
@Table(name = "special_disease_types")
@Getter
@Setter
@Schema(description = "专病类型配置")
public class SpecialDiseaseType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "主键ID")
    private Long id;

    @Column(name = "disease_code", length = 50, unique = true, nullable = false)
    @Schema(description = "专病编码")
    private String diseaseCode;

    @Column(name = "disease_name", length = 100, nullable = false)
    @Schema(description = "专病名称")
    private String diseaseName;

    @Column(name = "icd10_codes", columnDefinition = "TEXT")
    @Schema(description = "关联ICD-10编码(JSON数组)")
    private String icd10Codes;

    @Column(name = "category", length = 50)
    @Schema(description = "疾病分类")
    private String category;

    @Column(name = "description", columnDefinition = "TEXT")
    @Schema(description = "疾病描述")
    private String description;

    @Column(name = "inclusion_criteria", columnDefinition = "TEXT")
    @Schema(description = "纳入标准")
    private String inclusionCriteria;

    @Column(name = "exclusion_criteria", columnDefinition = "TEXT")
    @Schema(description = "排除标准")
    private String exclusionCriteria;

    @Column(name = "assessment_template", columnDefinition = "TEXT")
    @Schema(description = "评估量表模板(JSON)")
    private String assessmentTemplate;

    @Column(name = "core_indicators", columnDefinition = "TEXT")
    @Schema(description = "核心监测指标配置(JSON)")
    private String coreIndicators;

    @Column(name = "follow_up_template_id")
    @Schema(description = "默认随访模板ID")
    private Long followUpTemplateId;

    @Column(name = "risk_assessment_rules", columnDefinition = "TEXT")
    @Schema(description = "风险评估规则(JSON)")
    private String riskAssessmentRules;

    @Column(name = "management_guidelines", columnDefinition = "TEXT")
    @Schema(description = "管理指南")
    private String managementGuidelines;

    @Column(name = "icon", length = 100)
    @Schema(description = "图标")
    private String icon;

    @Column(name = "color", length = 20)
    @Schema(description = "主题色")
    private String color;

    @Column(name = "sort_order")
    @Schema(description = "排序")
    private Integer sortOrder;

    @Column(length = 20)
    @Schema(description = "状态(active/inactive)")
    private String status;

    @Column(name = "created_at", updatable = false)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "active";
        }
        if (sortOrder == null) {
            sortOrder = 0;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
