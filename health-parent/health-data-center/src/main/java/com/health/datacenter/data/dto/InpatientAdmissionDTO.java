package com.health.datacenter.data.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InpatientAdmissionDTO {
    private Long id;
    private Long empiId;
    private String admissionNo;
    private LocalDateTime admissionDate;
    private LocalDateTime dischargeDate;
    private String deptName;
    private String ward;
    private String bedNo;
    private String attendingDoctorName;
    private String admissionDiagnosis;
    private String dischargeDiagnosis;
    private String status;
    private Integer totalDays;
}
