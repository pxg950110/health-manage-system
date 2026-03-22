package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

@Data
public class PrescriptionDrugItem {
    private String drugName;
    private String specification;
    private String dosage;
    private String frequency;
    private String usageMethod;
    private Integer days;
}
