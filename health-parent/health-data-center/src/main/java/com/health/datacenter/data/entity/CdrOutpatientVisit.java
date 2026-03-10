package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR门诊记录表
 * 记录患者在门诊的就诊信息
 */
@Data
@Entity
@Table(name = "cdr_outpatient_visit", indexes = {
    @Index(name = "idx_cdr_op_visit_patient", columnList = "patient_id"),
    @Index(name = "idx_cdr_op_visit_empi", columnList = "empi"),
    @Index(name = "idx_cdr_op_visit_date", columnList = "visit_date"),
    @Index(name = "idx_cdr_op_visit_no", columnList = "visit_no")
})
public class CdrOutpatientVisit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "visit_id", unique = true, nullable = false, length = 50)
    private String visitId;

    @Column(name = "patient_id", nullable = false, length = 50)
    private String patientId;

    @Column(name = "empi", length = 50)
    private String empi;

    @Column(name = "visit_no", length = 50)
    private String visitNo;

    @Column(name = "visit_date")
    private LocalDate visitDate;

    @Column(name = "dept_code", length = 20)
    private String deptCode;

    @Column(name = "dept_name", length = 100)
    private String deptName;

    @Column(name = "doctor_code", length = 20)
    private String doctorCode;

    @Column(name = "doctor_name", length = 100)
    private String doctorName;

    @Column(name = "visit_type", length = 20)
    private String visitType;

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
