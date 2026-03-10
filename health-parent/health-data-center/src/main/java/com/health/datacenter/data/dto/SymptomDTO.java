package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 症状DTO
 */
@Data
public class SymptomDTO {

    private Long id;

    private String name;

    private String nameEn;

    private String category;

    private String bodyPart;

    private String description;

    private String severityLevels;

    private String relatedDiseases;

    private String commonCauses;

    private String whenToSeeDoctor;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
