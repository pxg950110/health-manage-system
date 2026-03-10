package com.health.support.metadata.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 专病患者实体
 */
@Data
@Entity
@Table(name = "disease_patient", indexes = {
    @Index(name = "idx_disease_patient_disease_id", columnList = "disease_id"),
    @Index(name = "idx_disease_patient_empi", columnList = "empi"),
    @Index(name = "idx_disease_patient_patient_id", columnList = "patient_id")
})
@EntityListeners(AuditingEntityListener.class)
public class DiseasePatient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "disease_id", nullable = false)
    private Long diseaseId;

    @Column(name = "empi", nullable = false, length = 50)
    private String empi;

    @Column(name = "patient_id")
    private Long patientId;

    @Column(name = "enrollment_date")
    private LocalDate enrollmentDate;

    @Column(name = "stage", length = 50)
    private String stage;

    @Column(name = "severity", length = 20)
    private String severity;

    @Column(name = "risk_level", length = 20)
    private String riskLevel;

    @Column(name = "comorbidities", columnDefinition = "TEXT")
    private String comorbidities;

    @Column(name = "status", length = 20)
    private String status = "active";

    @Column(name = "last_visit_date")
    private LocalDate lastVisitDate;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disease_id", insertable = false, updatable = false)
    private DiseaseDefinition diseaseDefinition;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (enrollmentDate == null) {
            enrollmentDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
