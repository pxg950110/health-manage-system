package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

@Data
public class LabResultItem {
    private String itemCode;
    private String itemName;
    private String resultValue;
    private String unit;
    private String abnormalFlag;
    private String referenceRange;
}
