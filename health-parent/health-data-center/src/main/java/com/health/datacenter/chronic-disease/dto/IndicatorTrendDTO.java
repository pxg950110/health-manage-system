package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

import java.util.List;

@Data
public class IndicatorTrendDTO {
    private String code;
    private String name;
    private String unit;
    private List<TrendPoint> data;
    private String trend;
    private Double changeRate;
    private Double referenceMin;
    private Double referenceMax;
}
