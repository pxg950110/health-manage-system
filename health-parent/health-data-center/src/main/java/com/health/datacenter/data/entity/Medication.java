package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "medications")
public class Medication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
