package com.health.management.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 体检列表DTO
 */
@Data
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
