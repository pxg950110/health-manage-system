package com.health.datacenter.cdr.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * CDR诊断记录实体
 */
@Data
@Entity
@Table(name = "cdr_diagnosis", indexes = {
    @Index(name = "idx_diagnosis_empi", columnList = "empi"),
    @Index(name = "idx_diagnosis_code", columnList = "diagnosisCode"),
    @Index(name = "idx_diagnosis_date", columnList = "diagnosisDate")
})
public class CdrDiagnosis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String empi;

    @Column(length = 50)
    private String visitId;

    @Column(length = 20)
    private String visitType; // outpatient, inpatient

    @Column(length = 50)
    private String visitDate;

    @Column(length = 50)
    private String deptCode;

    @Column(length = 100)
    private String deptName;

    @Column(length = 100)
    private String doctorName;

    @Column(length = 20)
    private String diagnosisType; // main, secondary

    @Column(length = 50)
    private String diagnosisCode;

    @Column(length = 200)
    private String diagnosisName;

    @Column(length = 50)
    private String diagnosisDate;

    @Column(length = 100)
    private String patientName;

    @Column(length = 50)
    private String patientIdCard;

    @Column(length = 10)
    private String patientGender;

    @Column(length = 20)
    private String patientBirthDate;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
