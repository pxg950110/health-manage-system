package com.health.management.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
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
}
