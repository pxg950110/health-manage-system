package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

@Data
public class IndicatorSummary {
    private Double average;
    private Double abnormalRate;
    private String trend;
}
