package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

import java.util.List;

@Data
public class LabHistoryItem {
    private String reportId;
    private String reportNo;
    private String examType;
    private String reportDate;
    private Integer abnormalCount;
    private Integer totalCount;
    private List<LabResultItem> results;
}
