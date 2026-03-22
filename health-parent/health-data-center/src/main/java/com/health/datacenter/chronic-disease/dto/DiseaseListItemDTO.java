package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DiseaseListItemDTO {
    private String id;
    private String name;
    private String code;
    private String icon;
    private String color;
    private String description;
    private String status;
    private Long patientCount;
    private Map<String, Long> riskDistribution;
    private List<String> keyIndicators;
}
