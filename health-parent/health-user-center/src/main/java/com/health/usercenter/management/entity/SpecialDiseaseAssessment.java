package com.health.usercenter.management.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 专病评估记录实体类
 * 用于记录患者的专病评估详情
 */
@Entity
@Table(name = "special_disease_assessments", indexes = {
    @Index(name = "idx_assessment_record_id", columnList = "record_id"),
    @Index(name = "idx_assessment_patient_id", columnList = "patient_id"),
    @Index(name = "idx_assessment_disease_type_id", columnList = "disease_type_id"),
    @Index(name = "idx_assessment_date", columnList = "assessment_date")
})
@Getter
@Setter
@Schema(description = "专病评估记录")
public class SpecialDiseaseAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "主键ID")
    private Long id;

    @Column(name = "record_id", nullable = false)
    @Schema(description = "专病档案ID")
    private Long recordId;

    @Column(name = "patient_id", nullable = false)
    @Schema(description = "患者ID")
    private Long patientId;

    @Column(name = "disease_type_id", nullable = false)
    @Schema(description = "专病类型ID")
    private Long diseaseTypeId;

    @Column(name = "assessment_type", length = 50)
    @Schema(description = "评估类型(initial/follow_up/annual/special)")
    private String assessmentType;

    @Column(name = "assessment_date", nullable = false)
    @Schema(description = "评估日期")
    private LocalDate assessmentDate;

    @Column(name = "assessor_id")
    @Schema(description = "评估人ID")
    private Long assessorId;

    @Column(name = "assessor_name", length = 100)
    @Schema(description = "评估人姓名")
    private String assessorName;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "评估项目详情(JSON)")
    private String items;

    @Column(name = "total_score")
    @Schema(description = "总分")
    private Integer totalScore;

    @Column(name = "risk_level", length = 20)
    @Schema(description = "风险等级(low/medium/high/very_high)")
    private String riskLevel;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "建议")
    private String recommendations;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "备注")
    private String notes;

    @Column(name = "created_at", updatable = false)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (assessmentDate == null) {
            assessmentDate = LocalDate.now();
        }
    }
}
