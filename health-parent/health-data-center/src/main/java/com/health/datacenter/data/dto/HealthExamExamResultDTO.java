package com.health.datacenter.data.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class HealthExamExamResultDTO {
    private Long id;
    private Long examId;
    private String examItemCode;
    private String examItemName;
    private String examCategory;
    private String examPart;
    private String result;
    private String resultUnit;
    private Boolean isAbnormal;
    private String abnormalFlag;
    private String refRange;
    private String description;
}
