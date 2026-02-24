package com.health.management.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "chronic_disease_records")
public class ChronicDiseaseRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "patient_name", length = 100)
    private String patientName;

    @Column(name = "patient_no", length = 50)
    private String patientNo;

    @Column(name = "disease_type_id")
    private Long diseaseTypeId;

    @Column(name = "disease_name", length = 100)
    private String diseaseName;

    @Column(name = "disease_category", length = 50)
    private String diseaseCategory;

    @Column(name = "diagnosis_date")
    private LocalDate diagnosisDate;

    @Column(name = "diagnosis_hospital", length = 200)
    private String diagnosisHospital;

    @Column(name = "diagnosis_doctor", length = 100)
    private String diagnosisDoctor;

    @Column(name = "icd_code", length = 20)
    private String icdCode;

    @Column(length = 20)
    private String severity;

    @Column(length = 50)
    private String stage;

    @Column(columnDefinition = "jsonb")
    private String complications;

    @Column(name = "management_plan", columnDefinition = "TEXT")
    private String managementPlan;

    @Column(name = "target_values", columnDefinition = "jsonb")
    private String targetValues;

    @Column(name = "follow_up_frequency")
    private Integer followUpFrequency;

    @Column(name = "next_follow_up")
    private LocalDate nextFollowUp;

    @Column(columnDefinition = "jsonb")
    private String medications;

    @Column(length = 20)
    private String status;

    @Column(name = "last_follow_up_date")
    private LocalDate lastFollowUpDate;

    @Column(name = "follow_up_count")
    private Integer followUpCount;

    @Column(name = "risk_score")
    private Integer riskScore;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) status = "active";
        if (followUpCount == null) followUpCount = 0;
        if (followUpFrequency == null) followUpFrequency = 30;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Manual getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    
    public String getPatientNo() { return patientNo; }
    public void setPatientNo(String patientNo) { this.patientNo = patientNo; }
    
    public Long getDiseaseTypeId() { return diseaseTypeId; }
    public void setDiseaseTypeId(Long diseaseTypeId) { this.diseaseTypeId = diseaseTypeId; }
    
    public String getDiseaseName() { return diseaseName; }
    public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }
    
    public String getDiseaseCategory() { return diseaseCategory; }
    public void setDiseaseCategory(String diseaseCategory) { this.diseaseCategory = diseaseCategory; }
    
    public LocalDate getDiagnosisDate() { return diagnosisDate; }
    public void setDiagnosisDate(LocalDate diagnosisDate) { this.diagnosisDate = diagnosisDate; }
    
    public String getDiagnosisHospital() { return diagnosisHospital; }
    public void setDiagnosisHospital(String diagnosisHospital) { this.diagnosisHospital = diagnosisHospital; }
    
    public String getDiagnosisDoctor() { return diagnosisDoctor; }
    public void setDiagnosisDoctor(String diagnosisDoctor) { this.diagnosisDoctor = diagnosisDoctor; }
    
    public String getIcdCode() { return icdCode; }
    public void setIcdCode(String icdCode) { this.icdCode = icdCode; }
    
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    
    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }
    
    public String getComplications() { return complications; }
    public void setComplications(String complications) { this.complications = complications; }
    
    public String getManagementPlan() { return managementPlan; }
    public void setManagementPlan(String managementPlan) { this.managementPlan = managementPlan; }
    
    public String getTargetValues() { return targetValues; }
    public void setTargetValues(String targetValues) { this.targetValues = targetValues; }
    
    public Integer getFollowUpFrequency() { return followUpFrequency; }
    public void setFollowUpFrequency(Integer followUpFrequency) { this.followUpFrequency = followUpFrequency; }
    
    public LocalDate getNextFollowUp() { return nextFollowUp; }
    public void setNextFollowUp(LocalDate nextFollowUp) { this.nextFollowUp = nextFollowUp; }
    
    public String getMedications() { return medications; }
    public void setMedications(String medications) { this.medications = medications; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDate getLastFollowUpDate() { return lastFollowUpDate; }
    public void setLastFollowUpDate(LocalDate lastFollowUpDate) { this.lastFollowUpDate = lastFollowUpDate; }
    
    public Integer getFollowUpCount() { return followUpCount; }
    public void setFollowUpCount(Integer followUpCount) { this.followUpCount = followUpCount; }
    
    public Integer getRiskScore() { return riskScore; }
    public void setRiskScore(Integer riskScore) { this.riskScore = riskScore; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
