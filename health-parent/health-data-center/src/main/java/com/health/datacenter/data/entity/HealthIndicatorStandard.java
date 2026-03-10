package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "health_indicator_standards")
public class HealthIndicatorStandard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
