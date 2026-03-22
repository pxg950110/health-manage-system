package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

@Data
public class StatisticsSummary {
    private Long totalPatients;
    private Long newPatientsThisMonth;
    private Long highRiskCount;
    private Long pendingFollowUp;
}
