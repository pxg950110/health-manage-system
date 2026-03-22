package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

@Data
public class DiagnosisHistoryItem {
    private String diagnosisCode;
    private String diagnosisName;
    private String diagnosisDate;
    private String department;
    private String doctor;
    private String visitType;
    private String diagnosisType;
}
