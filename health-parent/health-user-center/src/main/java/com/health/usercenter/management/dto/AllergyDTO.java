package com.health.usercenter.management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 患者过敏史DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AllergyDTO {
    private Long id;
    private Long patientId;
    private String allergenType;
    private String allergenName;
    private String allergenCode;
    private String severity;
    private String reactionSymptoms;
    private LocalDate firstOccurrenceDate;
    private LocalDate lastOccurrenceDate;
    private String confirmedMethod;
    private String notes;
    private Boolean isActive;
    private Long createdBy;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
