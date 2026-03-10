package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 健康指标标准DTO
 */
@Data
public class HealthIndicatorStandardDTO {

    private Long id;

    private String indicatorName;

    private String indicatorCode;

    private String category;

    private String unit;

    private String description;

    private String normalRanges;

    private String warningThresholds;

    private String dangerThresholds;

    private String influencingFactors;

    private String measurementMethod;

    private String frequencyRecommendation;

    private String relatedDiseases;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
