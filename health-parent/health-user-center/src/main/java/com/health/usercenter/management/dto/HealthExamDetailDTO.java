package com.health.usercenter.management.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.List;

/**
 * 体检详情DTO
 */
@Data
@Getter
@Setter
public class HealthExamDetailDTO {
    private Long id;
    private String examNo;
    private Long patientId;
    private String patientName;
    private String empi;
    private String examType;
    private String examDate;
    private String examOrg;
    private String examiner;
    private String status;
    private BigDecimal totalScore;
    private String healthAssessment;
    private String suggestions;
    private Integer abnormalCount;
    private List<LabResultDTO> labResults;
    private List<ExamResultDTO> examResults;
    
    @Data
    public static class LabResultDTO {
        private Long id;
        private String labCategory;
        private String labItemName;
        private String labItemCode;
        private String resultValue;
        private String resultUnit;
        private BigDecimal referenceMin;
        private BigDecimal referenceMax;
        private String referenceRange;
        private Boolean isAbnormal;
        private String abnormalFlag;
    }
    
    @Data
    public static class ExamResultDTO {
        private Long id;
        private String examCategory;
        private String examItemName;
        private String examItemCode;
        private String resultValue;
        private Boolean isAbnormal;
        private String examinerComment;
    }
}

