package com.health.support.metadata.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 专病定义实体
 */
@Data
@Entity
@Table(name = "disease_definition")
@EntityListeners(AuditingEntityListener.class)
public class DiseaseDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "disease_code", unique = true, nullable = false, length = 50)
    private String diseaseCode;

    @Column(name = "disease_name", nullable = false, length = 100)
    private String diseaseName;

    @Column(name = "icd10_codes", columnDefinition = "TEXT")
    private String icd10Codes;

    @Column(name = "category", length = 50)
    private String category;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "inclusion_criteria", columnDefinition = "TEXT")
    private String inclusionCriteria;

    @Column(name = "exclusion_criteria", columnDefinition = "TEXT")
    private String exclusionCriteria;

    @Column(name = "status", length = 20)
    private String status = "active";

    @Column(name = "created_by")
    private Long createdBy;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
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
