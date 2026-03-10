package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * CDR病案首页实体
 */
@Data
@Entity
@Table(name = "cdr_medical_record")
public class CdrMedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "empi", length = 50)
    private String empi;

    @Column(name = "visit_id", length = 50)
    private String visitId;

    @Column(name = "visit_type", length = 20)
    private String visitType;

    @Column(name = "record_no", length = 50)
    private String recordNo;

    @Column(name = "admission_date")
    private LocalDateTime admissionDate;

    @Column(name = "discharge_date")
    private LocalDateTime dischargeDate;

    @Column(name = "dept_code", length = 20)
    private String deptCode;

    @Column(name = "dept_name", length = 100)
    private String deptName;

    @Column(name = "ward_name", length = 50)
    private String wardName;

    @Column(name = "bed_no", length = 20)
    private String bedNo;

    @Column(name = "attending_doctor", length = 50)
    private String attendingDoctor;

    @Column(name = "chief_doctor", length = 50)
    private String chiefDoctor;

    @Column(name = "resident_doctor", length = 50)
    private String residentDoctor;

    @Column(name = "admission_diagnosis", columnDefinition = "TEXT")
    private String admissionDiagnosis;

    @Column(name = "discharge_diagnosis", columnDefinition = "TEXT")
    private String dischargeDiagnosis;

    @Column(name = "discharge_diagnosis_icd", columnDefinition = "TEXT")
    private String dischargeDiagnosisIcd;

    @Column(name = "chief_complaint", columnDefinition = "TEXT")
    private String chiefComplaint;

    @Column(name = "present_illness", columnDefinition = "TEXT")
    private String presentIllness;

    @Column(name = "past_history", columnDefinition = "TEXT")
    private String pastHistory;

    @Column(name = "personal_history", columnDefinition = "TEXT")
    private String personalHistory;

    @Column(name = "family_history", columnDefinition = "TEXT")
    private String familyHistory;

    @Column(name = "physical_exam", columnDefinition = "TEXT")
    private String physicalExam;

    @Column(name = "auxiliary_exam", columnDefinition = "TEXT")
    private String auxiliaryExam;

    @Column(name = "treatment_summary", columnDefinition = "TEXT")
    private String treatmentSummary;

    @Column(name = "discharge_instruction", columnDefinition = "TEXT")
    private String dischargeInstruction;

    @Column(name = "discharge_condition", length = 50)
    private String dischargeCondition;

    @Column(name = "total_cost")
    private BigDecimal totalCost;

    @Column(name = "record_status", length = 20)
    private String recordStatus;

    @Column(name = "quality_score")
    private Integer qualityScore;

    @Column(name = "created_at")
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

