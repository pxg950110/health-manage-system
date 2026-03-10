package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * CDR健康档案关联表
 * 用于关联CDR患者与个人健康档案
 */
@Data
@Entity
@Table(name = "cdr_health_profile_link", indexes = {
    @Index(name = "idx_cdr_link_patient", columnList = "patient_id"),
    @Index(name = "idx_cdr_link_profile", columnList = "health_profile_id"),
    @Index(name = "idx_cdr_link_type", columnList = "link_type"),
    @Index(name = "idx_cdr_link_status", columnList = "link_status")
})
public class CdrHealthProfileLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "link_id", unique = true, nullable = false, length = 50)
    private String linkId;

    @Column(name = "patient_id", nullable = false, length = 50)
    private String patientId;

    @Column(name = "health_profile_id", nullable = false)
    private Long healthProfileId;

    @Column(name = "link_type", length = 20)
    private String linkType;

    @Column(name = "link_status", length = 20)
    private String linkStatus;

    @Column
    private Boolean verified = false;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (verified == null) verified = false;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
