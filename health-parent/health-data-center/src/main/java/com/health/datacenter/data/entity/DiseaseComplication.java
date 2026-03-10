package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "disease_complications")
public class DiseaseComplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long diseaseId;

    private String complicationName;

    private String description;

    private String probability;

    private String riskFactors;

    private String preventionMethods;

    private String earlySymptoms;

    @Column(updatable = false)
    private LocalDateTime createdAt;
}
