package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 患者疾病记录DTO
 */
@Data
public class PatientDiseaseDTO {

    private Long id;

    private Long userId;

    private Long diseaseId;

    private String diseaseName;

    private String category;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate diagnosisDate;

    private String diagnosisStatus;

    private String severity;

    private String stage;

    private Boolean isActive;

    private String notes;

    private String diagnosedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime firstDiagnosedAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
