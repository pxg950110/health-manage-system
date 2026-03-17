package com.health.usercenter.management.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 专病随访模板实体类
 * 用于配置专病的标准随访方案
 */
@Entity
@Table(name = "special_disease_follow_templates", indexes = {
    @Index(name = "idx_template_disease_type_id", columnList = "disease_type_id"),
    @Index(name = "idx_template_code", columnList = "template_code"),
    @Index(name = "idx_template_status", columnList = "status")
})
@Getter
@Setter
@Schema(description = "专病随访模板")
public class SpecialDiseaseFollowTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "主键ID")
    private Long id;

    @Column(name = "disease_type_id", nullable = false)
    @Schema(description = "专病类型ID")
    private Long diseaseTypeId;

    @Column(name = "template_name", length = 100, nullable = false)
    @Schema(description = "模板名称")
    private String templateName;

    @Column(name = "template_code", length = 50, unique = true)
    @Schema(description = "模板编码")
    private String templateCode;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "描述")
    private String description;

    @Column(name = "follow_up_items", columnDefinition = "TEXT")
    @Schema(description = "随访项目配置(JSON)")
    private String followUpItems;

    @Column(name = "frequency_days")
    @Schema(description = "随访频率(天)")
    private Integer frequencyDays;

    @Column(name = "applicable_stages", length = 200)
    @Schema(description = "适用分期(逗号分隔)")
    private String applicableStages;

    @Column(name = "applicable_risk_levels", length = 200)
    @Schema(description = "适用风险等级(逗号分隔)")
    private String applicableRiskLevels;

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
        if (frequencyDays == null) {
            frequencyDays = 30;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
