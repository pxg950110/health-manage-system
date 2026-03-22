package com.health.datacenter.chronicdisease.dto;

import com.health.datacenter.chronicdisease.entity.PatientChronicDiseaseRecord;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class PatientChronicDiseaseDTO {
    private String id;
    private String empi;
    private String patientName;
    private String gender;
    private String birthDate;
    private String phone;

    private String diseaseId;
    private String diseaseCode;
    private String diseaseName;
    private String diagnosisDate;

    private Map<String, IndicatorValueDTO> currentIndicators;
    private String riskLevel;
    private Integer riskScore;
    private Map<String, Object> riskFactors;

    private PatientChronicDiseaseRecord.FollowUpStatus followUpStatus;

    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
