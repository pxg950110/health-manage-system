package com.health.usercenter.management.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * 体检列表DTO
 */
@Data
@Getter
@Setter
public class HealthExamListDTO {
    private Long id;
    private String examNo;
    private Long patientId;
    private String patientName;
    private String empi;
    private String examType;
    private String examDate;
    private String examOrg;
    private String status;
    private BigDecimal totalScore;
    private Integer abnormalCount;
}

