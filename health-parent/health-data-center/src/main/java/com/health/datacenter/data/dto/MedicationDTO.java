package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 药品DTO
 */
@Data
public class MedicationDTO {

    private Long id;

    private String name;

    private String genericName;

    private String brandNames;

    private String category;

    private String dosageForm;

    private String strength;

    private String description;

    private String indications;

    private String contraindications;

    private String sideEffects;

    private String drugInteractions;

    private String precautions;

    private String storageRequirements;

    private String relatedDiseases;

    private Boolean isPrescription;

    private Boolean isActive;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
