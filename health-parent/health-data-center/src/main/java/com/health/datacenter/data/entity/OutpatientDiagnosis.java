package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "outpatient_diagnoses")
public class OutpatientDiagnosis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "visit_id", nullable = false)
    private Long visitId;

    @Column(name = "diagnosis_type", length = 20)
    private String diagnosisType;

    @Column(name = "diagnosis_order")
    private Integer diagnosisOrder;

    @Column(name = "icd_code", length = 10)
    private String icdCode;

    @Column(name = "diagnosis_name", length = 500)
    private String diagnosisName;

    @Column(name = "is_main")
    private Boolean isMain = false;

    @Column(name = "is_suspected")
    private Boolean isSuspected = false;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
