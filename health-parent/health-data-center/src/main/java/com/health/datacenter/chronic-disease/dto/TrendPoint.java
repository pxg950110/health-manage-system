package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

@Data
public class TrendPoint {
    private String date;
    private Double value;
    private String status;
}
