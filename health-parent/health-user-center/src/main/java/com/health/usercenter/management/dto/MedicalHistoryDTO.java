package com.health.usercenter.management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 患者病史DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalHistoryDTO {
    private Long id;
    private Long patientId;
    private String historyType;
    private String diseaseName;
    private String icdCode;
    private LocalDate diagnosisDate;
    private String treatmentHospital;
    private String treatmentSummary;
    private String recoveryStatus;
    private String complications;
    private String notes;
    private Long createdBy;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
