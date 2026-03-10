package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "patient_profiles")
public class PatientProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String bloodType;

    private String allergies;

    private String chronicDiseases;

    private String currentMedications;

    private String pastSurgeries;

    private String familyMedicalHistory;

    private String emergencyContact;

    private String primaryPhysician;

    private String insuranceInfo;

    private String lifestyleFactors;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
