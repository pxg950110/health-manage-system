package com.health.usercenter.management.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 专病档案实体类
 * 用于记录患者的专病诊断和管理信息
 */
@Entity
@Table(name = "special_disease_records", indexes = {
    @Index(name = "idx_patient_id", columnList = "patient_id"),
    @Index(name = "idx_disease_type_id", columnList = "disease_type_id"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_next_follow_up", columnList = "next_follow_up")
})
@Getter
@Setter
@Schema(description = "专病档案")
public class SpecialDiseaseRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "主键ID")
    private Long id;

    @Column(name = "patient_id", nullable = false)
    @Schema(description = "患者ID")
    private Long patientId;

    @Column(name = "patient_name", length = 100)
    @Schema(description = "患者姓名")
    private String patientName;

    @Column(name = "patient_no", length = 50)
    @Schema(description = "患者编号")
    private String patientNo;

    @Column(name = "disease_type_id", nullable = false)
    @Schema(description = "专病类型ID")
    private Long diseaseTypeId;

    @Column(name = "disease_code", length = 50)
    @Schema(description = "专病编码")
    private String diseaseCode;

    @Column(name = "disease_name", length = 100)
    @Schema(description = "专病名称")
    private String diseaseName;

    @Column(name = "diagnosis_date")
    @Schema(description = "诊断日期")
    private LocalDate diagnosisDate;

    @Column(name = "diagnosis_hospital", length = 200)
    @Schema(description = "诊断医院")
    private String diagnosisHospital;

    @Column(name = "diagnosis_doctor", length = 100)
    @Schema(description = "诊断医生")
    private String diagnosisDoctor;

    @Column(name = "icd_code", length = 20)
    @Schema(description = "ICD编码")
    private String icdCode;

    @Column(length = 20)
    @Schema(description = "严重程度(轻度/中度/重度)")
    private String severity;

    @Column(name = "risk_level", length = 20)
    @Schema(description = "风险等级(低危/中危/高危/极高危)")
    private String riskLevel;

    @Column(length = 50)
    @Schema(description = "疾病分期")
    private String stage;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "并发症(JSON数组)")
    private String complications;

    @Column(name = "management_plan", columnDefinition = "TEXT")
    @Schema(description = "管理方案")
    private String managementPlan;

    @Column(name = "target_values", columnDefinition = "TEXT")
    @Schema(description = "目标值配置(JSON)")
    private String targetValues;

    @Column(name = "follow_up_frequency")
    @Schema(description = "随访频率(天)")
    private Integer followUpFrequency;

    @Column(name = "next_follow_up")
    @Schema(description = "下次随访日期")
    private LocalDate nextFollowUp;

    @Column(name = "last_assessment_date")
    @Schema(description = "最后评估日期")
    private LocalDate lastAssessmentDate;

    @Column(name = "assessment_score")
    @Schema(description = "评估得分")
    private Integer assessmentScore;

    @Column(length = 20)
    @Schema(description = "档案状态(active/stable/controlled/worsening/closed)")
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
        if (followUpFrequency == null) {
            followUpFrequency = 30;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
