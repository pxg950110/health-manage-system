package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "patient_diseases")
public class PatientDisease {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private Long diseaseId;

    private LocalDate diagnosisDate;

    private String diagnosisStatus;

    private String severity;

    private String stage;

    private Boolean isActive;

    private String notes;

    private String diagnosedBy;

    private LocalDateTime firstDiagnosedAt;

    @Column(name = "assigned_doctor_id")
    private Long assignedDoctorId;

    @Column(name = "assigned_time")
    private LocalDateTime assignedTime;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
