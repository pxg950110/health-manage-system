package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "lab_tests")
public class LabTest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
