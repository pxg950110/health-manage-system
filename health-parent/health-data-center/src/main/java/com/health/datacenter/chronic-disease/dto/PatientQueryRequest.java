package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

@Data
public class PatientQueryRequest {
    private String diseaseId;
    private Integer page = 1;
    private Integer pageSize = 20;
    private String keyword;
    private String riskLevel;
    private String indicatorCode;
    private String indicatorStatus;
    private Boolean hasFollowUpDue;
    private String diagnosisDateStart;
    private String diagnosisDateEnd;
    private String ageGroup;
    private String gender;
}
