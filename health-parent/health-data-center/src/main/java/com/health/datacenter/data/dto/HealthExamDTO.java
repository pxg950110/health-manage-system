package com.health.datacenter.data.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class HealthExamDTO {
    private Long id;
    private Long empiId;
    private String examNo;
    private LocalDate examDate;
    private String examType;
    private String examOrg;
    private BigDecimal totalPrice;
    private String status;
    private String conclusion;
    private String suggestion;
    private String examiner;
}
