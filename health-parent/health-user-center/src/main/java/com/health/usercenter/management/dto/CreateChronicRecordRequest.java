package com.health.usercenter.management.dto;

import java.time.LocalDate;
import java.util.List;

public class CreateChronicRecordRequest {
    private Long patientId;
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
    private List<MedicationInfo> medications;

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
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
    public List<MedicationInfo> getMedications() { return medications; }
    public void setMedications(List<MedicationInfo> medications) { this.medications = medications; }

    public static class MedicationInfo {
        private String name;
        private String dosage;
        private String frequency;
        private String notes;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDosage() { return dosage; }
        public void setDosage(String dosage) { this.dosage = dosage; }
        public String getFrequency() { return frequency; }
        public void setFrequency(String frequency) { this.frequency = frequency; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
}

