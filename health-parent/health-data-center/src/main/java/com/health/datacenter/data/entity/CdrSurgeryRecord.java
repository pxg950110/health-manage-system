package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR手术记录表
 * 记录患者手术信息
 */
@Data
@Entity
@Table(name = "cdr_surgery_record", indexes = {
    @Index(name = "idx_cdr_surgery_patient", columnList = "patient_id"),
    @Index(name = "idx_cdr_surgery_admission", columnList = "admission_id"),
    @Index(name = "idx_cdr_surgery_date", columnList = "surgery_date"),
    @Index(name = "idx_cdr_surgery_no", columnList = "surgery_no")
})
public class CdrSurgeryRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "surgery_id", unique = true, nullable = false, length = 50)
    private String surgeryId;

    @Column(name = "patient_id", nullable = false, length = 50)
    private String patientId;

    @Column(name = "admission_id", length = 50)
    private String admissionId;

    @Column(name = "surgery_no", length = 50)
    private String surgeryNo;

    @Column(name = "surgery_date")
    private LocalDate surgeryDate;

    @Column(name = "surgery_code", length = 20)
    private String surgeryCode;

    @Column(name = "surgery_name", length = 500)
    private String surgeryName;

    @Column(name = "surgeon_code", length = 20)
    private String surgeonCode;

    @Column(name = "surgeon_name", length = 100)
    private String surgeonName;

    @Column(name = "anesthesia_type", length = 50)
    private String anesthesiaType;

    @Column(name = "surgery_level", length = 10)
    private String surgeryLevel;

    @Column(length = 20)
    private String status;

    // ========== 增强字段 ==========

    /**
     * ICD-9-CM3 手术编码
     */
    @Column(name = "icd9_code", length = 20)
    private String icd9Code;

    /**
     * 手术风险等级
     */
    @Column(name = "surgery_risk", length = 20)
    private String surgeryRisk;

    /**
     * 手术安全核查完成标志
     */
    @Column(name = "time_out_completed")
    private Boolean timeOutCompleted;

    /**
     * 手术部位标记标志
     */
    @Column(name = "site_marked")
    private Boolean siteMarked;

    /**
     * 术后访视日期
     */
    @Column(name = "postoperative_visit_date")
    private LocalDateTime postoperativeVisitDate;

    /**
     * 切口等级
     */
    @Column(name = "incision_grade", length = 10)
    private String incisionGrade;

    /**
     * 愈合等级
     */
    @Column(name = "healing_grade", length = 10)
    private String healingGrade;

    /**
     * 手术时长（分钟）
     */
    @Column(name = "surgery_duration")
    private Integer surgeryDuration;

    /**
     * 麻醉时长（分钟）
     */
    @Column(name = "anesthesia_duration")
    private Integer anesthesiaDuration;

    /**
     * 术中出血量（ml）
     */
    @Column(name = "blood_loss")
    private Integer bloodLoss;

    /**
     * 输血量（ml）
     */
    @Column(name = "blood_transfusion")
    private Integer bloodTransfusion;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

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
