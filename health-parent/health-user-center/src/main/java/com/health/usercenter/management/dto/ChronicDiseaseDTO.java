package com.health.usercenter.management.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ChronicDiseaseDTO {
    private Long id;
    private Long patientId;
    private String patientName;
    private Long diseaseTypeId;
    private String diseaseName;
    private LocalDate diagnosisDate;
    private String diagnosisHospital;
    private String diagnosisDoctor;
    private String icdCode;
    private String severity;
    private String stage;
    private List<String> complications;
    private String managementPlan;
    private String targetValues;
    private Integer followUpFrequency;
    private LocalDate nextFollowUp;
    private List<MedicationDTO> medications;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer followUpCount;
    private LocalDateTime lastFollowUpDate;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public Long getDiseaseTypeId() { return diseaseTypeId; }
    public void setDiseaseTypeId(Long diseaseTypeId) { this.diseaseTypeId = diseaseTypeId; }
    public String getDiseaseName() { return diseaseName; }
    public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }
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
    public List<String> getComplications() { return complications; }
    public void setComplications(List<String> complications) { this.complications = complications; }
    public String getManagementPlan() { return managementPlan; }
    public void setManagementPlan(String managementPlan) { this.managementPlan = managementPlan; }
    public String getTargetValues() { return targetValues; }
    public void setTargetValues(String targetValues) { this.targetValues = targetValues; }
    public Integer getFollowUpFrequency() { return followUpFrequency; }
    public void setFollowUpFrequency(Integer followUpFrequency) { this.followUpFrequency = followUpFrequency; }
    public LocalDate getNextFollowUp() { return nextFollowUp; }
    public void setNextFollowUp(LocalDate nextFollowUp) { this.nextFollowUp = nextFollowUp; }
    public List<MedicationDTO> getMedications() { return medications; }
    public void setMedications(List<MedicationDTO> medications) { this.medications = medications; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public Integer getFollowUpCount() { return followUpCount; }
    public void setFollowUpCount(Integer followUpCount) { this.followUpCount = followUpCount; }
    public LocalDateTime getLastFollowUpDate() { return lastFollowUpDate; }
    public void setLastFollowUpDate(LocalDateTime lastFollowUpDate) { this.lastFollowUpDate = lastFollowUpDate; }
}

