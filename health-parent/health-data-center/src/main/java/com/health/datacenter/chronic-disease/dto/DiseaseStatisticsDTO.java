package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

import java.util.Map;

@Data
public class DiseaseStatisticsDTO {
    private String diseaseCode;
    private String period;
    private Long totalPatients;
    private Long newPatients;
    private Map<String, Long> byRiskLevel;
    private Map<String, Long> byAgeGroup;
    private Map<String, Long> byGender;
    private Map<String, IndicatorStats> indicatorStats;
    private Long pendingFollowUp;
    private Long overdueFollowUp;
}
