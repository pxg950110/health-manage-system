package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR患者主索引表
 * 用于统一管理来自各业务系统的患者基本信息
 */
@Data
@Entity
@Table(name = "cdr_patient_master", indexes = {
    @Index(name = "idx_cdr_patient_empi", columnList = "empi"),
    @Index(name = "idx_cdr_patient_id_card", columnList = "id_card"),
    @Index(name = "idx_cdr_patient_phone", columnList = "phone"),
    @Index(name = "idx_cdr_patient_source", columnList = "source_system")
})
public class CdrPatientMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id", unique = true, nullable = false, length = 50)
    private String patientId;

    @Column(name = "empi", length = 50)
    private String empi;

    @Column(name = "patient_name", length = 100)
    private String patientName;

    @Column(length = 10)
    private String gender;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "id_card", length = 18)
    private String idCard;

    @Column(length = 20)
    private String phone;

    @Column(name = "source_system", length = 50)
    private String sourceSystem;

    @Column(name = "source_count")
    private Integer sourceCount = 0;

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
