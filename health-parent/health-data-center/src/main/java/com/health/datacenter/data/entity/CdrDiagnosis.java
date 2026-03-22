package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR诊断记录表
 * 记录门诊和住院的诊断信息
 */
@Data
@Entity
@Table(name = "cdr_diagnosis", indexes = {
    @Index(name = "idx_cdr_diagnosis_patient", columnList = "patient_id"),
    @Index(name = "idx_cdr_diagnosis_visit", columnList = "visit_id"),
    @Index(name = "idx_cdr_diagnosis_type", columnList = "diagnosis_type"),
    @Index(name = "idx_cdr_diagnosis_date", columnList = "diagnosis_date")
})
public class CdrDiagnosis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "diagnosis_id", unique = true, nullable = false, length = 50)
    private String diagnosisId;

    @Column(name = "patient_id", nullable = false, length = 50)
    private String patientId;

    @Column(name = "empi", length = 50)
    private String empi;

    @Column(name = "patient_name", length = 100)
    private String patientName;

    @Column(name = "visit_id", length = 50)
    private String visitId;

    @Column(name = "visit_type", length = 20)
    private String visitType;

    @Column(name = "diagnosis_code", length = 20)
    private String diagnosisCode;

    @Column(name = "diagnosis_name", length = 500)
    private String diagnosisName;

    @Column(name = "diagnosis_type", length = 20)
    private String diagnosisType;

    @Column(name = "diagnosis_date")
    private LocalDate diagnosisDate;

    @Column(name = "doctor_code", length = 20)
    private String doctorCode;

    @Column(name = "doctor_name", length = 100)
    private String doctorName;

    @Column(name = "dept_name", length = 100)
    private String deptName;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (empi == null) {
            empi = patientId;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
