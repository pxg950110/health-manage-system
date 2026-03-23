package com.health.usercenter.management.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 诊断标准实体类
 * 用于定义和管理各类专病的诊断标准配置
 */
@Entity
@Table(name = "diagnostic_criteria")
@Getter
@Setter
@Schema(description = "诊断标准")
public class DiagnosticCriteria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "主键ID")
    private Long id;

    @Column(name = "disease_type_id", nullable = false)
    @Schema(description = "关联的专病类型ID")
    private Long diseaseTypeId;

    @Column(name = "criteria_code", length = 50, unique = true, nullable = false)
    @Schema(description = "标准编码")
    private String criteriaCode;

    @Column(name = "criteria_name", length = 100, nullable = false)
    @Schema(description = "标准名称")
    private String criteriaName;

    @Column(name = "criteria_type", length = 20, nullable = false)
    @Schema(description = "标准类型(inclusion/exclusion/screening)")
    private String criteriaType;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "标准描述")
    private String description;

    @Column(columnDefinition = "TEXT", nullable = false)
    @Schema(description = "条件配置(JSON格式)")
    private String conditions;

    @Column(name = "priority")
    @Schema(description = "优先级(数值越小优先级越高)")
    private Integer priority = 0;

    @Column(name = "is_required")
    @Schema(description = "是否必须满足")
    private Boolean isRequired = false;

    @Column(length = 20)
    @Schema(description = "状态(active/inactive)")
    private String status = "active";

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
        if (priority == null) {
            priority = 0;
        }
        if (isRequired == null) {
            isRequired = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
