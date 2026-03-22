package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DashboardDataDTO {
    private ChronicDiseaseConfigDTO config;
    private StatisticsSummary statistics;
    private Map<String, IndicatorSummary> indicatorSummary;
    private List<Map<String, Object>> recentTrends;
}
