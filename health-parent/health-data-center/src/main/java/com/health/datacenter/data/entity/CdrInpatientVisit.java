package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR住院记录表
 * 记录患者的住院就诊信息
 */
@Data
@Entity
@Table(name = "cdr_inpatient_visit", indexes = {
    @Index(name = "idx_cdr_ip_visit_patient", columnList = "patient_id"),
    @Index(name = "idx_cdr_ip_visit_empi", columnList = "empi"),
    @Index(name = "idx_cdr_ip_visit_admission_date", columnList = "admission_date"),
    @Index(name = "idx_cdr_ip_visit_no", columnList = "admission_no")
})
public class CdrInpatientVisit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "admission_id", unique = true, nullable = false, length = 50)
    private String admissionId;

    @Column(name = "patient_id", nullable = false, length = 50)
    private String patientId;

    @Column(name = "empi", length = 50)
    private String empi;

    @Column(name = "admission_no", length = 50)
    private String admissionNo;

    @Column(name = "admission_date")
    private LocalDate admissionDate;

    @Column(name = "discharge_date")
    private LocalDate dischargeDate;

    @Column(name = "dept_code", length = 20)
    private String deptCode;

    @Column(name = "dept_name", length = 100)
    private String deptName;

    @Column(name = "ward_no", length = 20)
    private String wardNo;

    @Column(name = "bed_no", length = 20)
    private String bedNo;

    @Column(name = "admission_status", length = 20)
    private String admissionStatus;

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
