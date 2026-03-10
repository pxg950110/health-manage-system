package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "disease_medications")
public class DiseaseMedication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long diseaseId;

    private Long medicationId;

    private String usageType;

    private String dosageGuidance;

    private String durationGuidance;

    private String notes;

    private Boolean isStandardProtocol;

    @Column(updatable = false)
    private LocalDateTime createdAt;
}
