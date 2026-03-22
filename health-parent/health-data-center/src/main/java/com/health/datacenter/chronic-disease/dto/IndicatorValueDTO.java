package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

@Data
public class IndicatorValueDTO {
    private String code;
    private String name;
    private Object value;
    private String date;
    private String status;
    private String trend;
    private String unit;
    private Double referenceMin;
    private Double referenceMax;
}
