package com.health.datacenter.disease.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 专病患者实体
 * 记录患者与专病的关联信息
 */
@Data
@Entity
@Table(name = "disease_patient", indexes = {
    @Index(name = "idx_dp_disease", columnList = "disease_id"),
    @Index(name = "idx_dp_patient", columnList = "patient_id"),
    @Index(name = "idx_dp_empi", columnList = "empi"),
    @Index(name = "idx_dp_status", columnList = "status"),
    @Index(name = "idx_dp_enrollment", columnList = "enrollment_date")
})
public class DiseasePatient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 专病ID
     */
    @Column(name = "disease_id", nullable = false)
    private Long diseaseId;

    /**
     * 患者ID（关联CDR）
     */
    @Column(name = "patient_id", length = 50)
    private String patientId;

    /**
     * EMPI号
     */
    @Column(name = "empi", length = 50)
    private String empi;

    /**
     * 入组日期
     */
    @Column(name = "enrollment_date")
    private LocalDate enrollmentDate;

    /**
     * 疾病分期
     */
    @Column(name = "stage", length = 50)
    private String stage;

    /**
     * 严重程度：mild/moderate/severe/critical
     */
    @Column(name = "severity", length = 20)
    private String severity;

    /**
     * 风险等级：low/medium/high
     */
    @Column(name = "risk_level", length = 20)
    private String riskLevel;

    /**
     * 合并症（JSON数组）
     */
    @Column(name = "comorbidities", columnDefinition = "TEXT")
    private String comorbidities;

    /**
     * 状态：active/inactive/deceased/transferred
     */
    @Column(name = "status", length = 20)
    private String status = "active";

    /**
     * 最后就诊日期
     */
    @Column(name = "last_visit_date")
    private LocalDate lastVisitDate;

    /**
     * 随访状态：pending/overdue/completed
     */
    @Column(name = "follow_up_status", length = 20)
    private String followUpStatus;

    /**
     * 下次随访日期
     */
    @Column(name = "next_follow_up_date")
    private LocalDate nextFollowUpDate;

    /**
     * 入组来源：outpatient/inpatient/screening/referral
     */
    @Column(name = "enrollment_source", length = 20)
    private String enrollmentSource;

    /**
     * 负责医生ID
     */
    @Column(name = "responsible_doctor_id")
    private Long responsibleDoctorId;

    /**
     * 负责医生姓名
     */
    @Column(name = "responsible_doctor_name", length = 50)
    private String responsibleDoctorName;

    /**
     * 备注
     */
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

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
