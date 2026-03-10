package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR处方记录表
 * 记录门诊处方信息
 */
@Data
@Entity
@Table(name = "cdr_prescription", indexes = {
    @Index(name = "idx_cdr_prescription_patient", columnList = "patient_id"),
    @Index(name = "idx_cdr_prescription_visit", columnList = "visit_id"),
    @Index(name = "idx_cdr_prescription_date", columnList = "prescription_date"),
    @Index(name = "idx_cdr_prescription_no", columnList = "prescription_no")
})
public class CdrPrescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "prescription_id", unique = true, nullable = false, length = 50)
    private String prescriptionId;

    @Column(name = "patient_id", nullable = false, length = 50)
    private String patientId;

    @Column(name = "visit_id", length = 50)
    private String visitId;

    @Column(name = "prescription_no", length = 50)
    private String prescriptionNo;

    @Column(name = "prescription_date")
    private LocalDate prescriptionDate;

    @Column(name = "dept_code", length = 20)
    private String deptCode;

    @Column(name = "dept_name", length = 100)
    private String deptName;

    @Column(name = "doctor_code", length = 20)
    private String doctorCode;

    @Column(name = "doctor_name", length = 100)
    private String doctorName;

    @Column(name = "prescription_type", length = 20)
    private String prescriptionType;

    @Column(name = "drug_count")
    private Integer drugCount;

    @Column(name = "total_fee", precision = 10, scale = 2)
    private BigDecimal totalFee;

    @Column(length = 20)
    private String status;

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
