package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 检查项目DTO
 */
@Data
public class LabTestDTO {

    private Long id;

    private String name;

    private String nameEn;

    private String code;

    private String category;

    private String subcategory;

    private String description;

    private String sampleType;

    private String preparationInstructions;

    private String normalRanges;

    private String unit;

    private String turnaroundTime;

    private String costRange;

    private String relatedDiseases;

    private String relatedSymptoms;

    private Boolean isActive;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
