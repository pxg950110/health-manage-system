package com.health.management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CreateChronicRecordRequest {
    
    @NotNull(message = "患者ID不能为空")
    private Long patientId;

    private Long diseaseTypeId;

    @NotBlank(message = "疾病名称不能为空")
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

    @Data
    public static class MedicationInfo {
        private String name;
        private String dosage;
        private String frequency;
        private String notes;
    }
}
