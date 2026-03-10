package com.health.datacenter.data.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class HealthExamLabResultDTO {
    private Long id;
    private Long examId;
    private String labItemCode;
    private String labItemName;
    private String labCategory;
    private String result;
    private String resultUnit;
    private Boolean isAbnormal;
    private String abnormalFlag;
    private BigDecimal refRangeLow;
    private BigDecimal refRangeHigh;
    private String description;
}
