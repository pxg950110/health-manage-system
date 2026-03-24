package com.health.usercenter.management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 患者家族史DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FamilyHistoryDTO {
    private Long id;
    private Long patientId;
    private String relationship;
    private String relativeName;
    private String diseaseName;
    private String icdCode;
    private Integer diagnosisAge;
    private Boolean isDeceased;
    private Integer deathAge;
    private String deathCause;
    private String notes;
    private Long createdBy;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
