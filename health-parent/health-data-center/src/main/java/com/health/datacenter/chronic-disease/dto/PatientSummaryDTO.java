package com.health.datacenter.chronicdisease.dto;

import com.health.datacenter.chronicdisease.entity.PatientChronicDiseaseRecord;
import lombok.Data;

import java.util.Map;

@Data
public class PatientSummaryDTO {
    private String empi;
    private String patientName;
    private String gender;
    private String birthDate;
    private String phone;
    private String diseaseCode;
    private String diagnosisDate;
    private String riskLevel;
    private Map<String, IndicatorValueDTO> currentIndicators;
    private PatientChronicDiseaseRecord.FollowUpStatus followUpStatus;
}
