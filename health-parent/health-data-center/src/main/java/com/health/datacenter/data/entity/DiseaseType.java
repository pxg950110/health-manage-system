package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "disease_types")
public class DiseaseType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String category;

    private String description;

    private String symptoms;

    private String riskFactors;

    private String recommendedTests;

    private String icdCode;

    private String synonyms;

    private String prevalenceRate;

    private String ageGroupMostAffected;

    private String genderPreference;

    private Boolean chronic;

    private Boolean contagious;

    private String hereditaryFactors;

    private String preventionMethods;

    private String treatmentPrinciples;

    private String prognosis;

    private String referenceUrl;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
