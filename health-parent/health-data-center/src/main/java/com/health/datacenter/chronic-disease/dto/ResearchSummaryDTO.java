package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ResearchSummaryDTO {
    private String diseaseId;
    private DateRange period;
    private PopulationStats population;
    private Map<String, IndicatorStats> indicatorStats;
    private TrendData trends;
}

@Data
class DateRange {
    private String start;
    private String end;
}

@Data
class PopulationStats {
    private Long total;
    private Long newPatients;
    private Map<String, Long> byRiskLevel;
    private Map<String, Long> byAgeGroup;
    private Map<String, Long> byGender;
}

@Data
class IndicatorStats {
    private Double mean;
    private Double median;
    private Double stdDev;
    private Double min;
    private Double max;
    private Double abnormalRate;
}

@Data
class TrendData {
    private List<Map<String, Object>> patientCount;
    private Map<String, List<Map<String, Object>>> indicatorAverages;
}
