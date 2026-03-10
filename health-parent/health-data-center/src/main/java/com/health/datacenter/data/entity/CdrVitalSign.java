package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR生命体征表
 * 记录患者生命体征数据
 */
@Data
@Entity
@Table(name = "cdr_vital_sign", indexes = {
    @Index(name = "idx_cdr_vital_patient", columnList = "patient_id"),
    @Index(name = "idx_cdr_vital_visit", columnList = "visit_id"),
    @Index(name = "idx_cdr_vital_date", columnList = "measure_date"),
    @Index(name = "idx_cdr_vital_type", columnList = "measure_type")
})
public class CdrVitalSign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vital_id", unique = true, nullable = false, length = 50)
    private String vitalId;

    @Column(name = "patient_id", nullable = false, length = 50)
    private String patientId;

    @Column(name = "visit_id", length = 50)
    private String visitId;

    @Column(name = "measure_date")
    private LocalDate measureDate;

    @Column(name = "measure_type", length = 20)
    private String measureType;

    @Column(name = "systolic_bp", precision = 5, scale = 1)
    private BigDecimal systolicBp;

    @Column(name = "diastolic_bp", precision = 5, scale = 1)
    private BigDecimal diastolicBp;

    @Column(name = "heart_rate")
    private Integer heartRate;

    @Column(name = "temperature", precision = 4, scale = 1)
    private BigDecimal temperature;

    @Column(name = "weight", precision = 5, scale = 1)
    private BigDecimal weight;

    @Column(name = "height", precision = 5, scale = 1)
    private BigDecimal height;

    @Column(name = "bmi", precision = 5, scale = 1)
    private BigDecimal bmi;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
