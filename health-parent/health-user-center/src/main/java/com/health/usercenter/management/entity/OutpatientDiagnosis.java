package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "outpatient_diagnoses")
public class OutpatientDiagnosis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "visit_id", nullable = false)
    private Long visitId;
    @Column(name = "patient_id", nullable = false)
    private Long patientId;
    @Column(name = "diagnosis_type", length = 20)
    private String diagnosisType;
    @Column(name = "diagnosis_code", length = 20)
    private String diagnosisCode;
    @Column(name = "diagnosis_name", length = 500)
    private String diagnosisName;
    @Column(name = "diagnosis_date")
    private java.time.LocalDate diagnosisDate;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getVisitId() { return visitId; }
    public void setVisitId(Long visitId) { this.visitId = visitId; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public String getDiagnosisType() { return diagnosisType; }
    public void setDiagnosisType(String diagnosisType) { this.diagnosisType = diagnosisType; }
    public String getDiagnosisCode() { return diagnosisCode; }
    public void setDiagnosisCode(String diagnosisCode) { this.diagnosisCode = diagnosisCode; }
    public String getDiagnosisName() { return diagnosisName; }
    public void setDiagnosisName(String diagnosisName) { this.diagnosisName = diagnosisName; }
    public java.time.LocalDate getDiagnosisDate() { return diagnosisDate; }
    public void setDiagnosisDate(java.time.LocalDate diagnosisDate) { this.diagnosisDate = diagnosisDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

