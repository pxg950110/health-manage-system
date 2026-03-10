package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "inpatient_admission")
public class InpatientAdmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "empi_id", nullable = false)
    private Long empiId;

    @Column(name = "admission_no", unique = true, length = 50)
    private String admissionNo;

    @Column(name = "admission_date", nullable = false)
    private LocalDateTime admissionDate;

    @Column(name = "discharge_date")
    private LocalDateTime dischargeDate;

    @Column(name = "dept_id")
    private Long deptId;

    @Column(name = "dept_name", length = 100)
    private String deptName;

    @Column(length = 50)
    private String ward;

    @Column(name = "bed_no", length = 20)
    private String bedNo;

    @Column(name = "attending_doctor_id")
    private Long attendingDoctorId;

    @Column(name = "attending_doctor_name", length = 100)
    private String attendingDoctorName;

    @Column(name = "primary_nurse_id")
    private Long primaryNurseId;

    @Column(name = "primary_nurse_name", length = 100)
    private String primaryNurseName;

    @Column(name = "admission_diagnosis", columnDefinition = "TEXT")
    private String admissionDiagnosis;

    @Column(name = "discharge_diagnosis", columnDefinition = "TEXT")
    private String dischargeDiagnosis;

    @Column(length = 20)
    private String status;

    @Column(name = "total_days")
    private Integer totalDays;

    @Column(name = "total_fee")
    private java.math.BigDecimal totalFee;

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
