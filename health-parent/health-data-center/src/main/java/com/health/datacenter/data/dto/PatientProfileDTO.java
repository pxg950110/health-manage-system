package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 患者档案DTO
 */
@Data
public class PatientProfileDTO {

    private Long id;

    private Long userId;

    private String username;

    private String bloodType;

    private String allergies;

    private String chronicDiseases;

    private String currentMedications;

    private String pastSurgeries;

    private String familyMedicalHistory;

    private String emergencyContact;

    private String primaryPhysician;

    private String insuranceInfo;

    private String lifestyleFactors;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
