package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

@Data
public class IndicatorHistoryDTO {
    private String date;
    private Object value;
    private String status;
    private String unit;
    private String reportId;
}
