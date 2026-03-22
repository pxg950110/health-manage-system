package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

@Data
public class PendingFollowUpDTO {
    private String empi;
    private String patientName;
    private String riskLevel;
    private String nextFollowUpDate;
    private Boolean overdue;
    private Integer overdueDays;
    private String phone;
}
