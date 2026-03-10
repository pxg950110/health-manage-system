package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "disease_lab_tests")
public class DiseaseLabTest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long diseaseId;

    private Long labTestId;

    private String testPurpose;

    private Integer importance;

    private String frequencyRecommendation;

    private String notes;

    @Column(updatable = false)
    private LocalDateTime createdAt;
}
