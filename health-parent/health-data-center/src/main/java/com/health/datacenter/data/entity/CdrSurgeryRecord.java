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
