package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * CDR EMPI关联实体
 * 用于跨系统患者主索引关联
 */
@Data
@Entity
@Table(name = "cdr_empi_link", indexes = {
    @Index(name = "idx_cdr_empi_link_empi", columnList = "empi"),
    @Index(name = "idx_cdr_empi_link_source", columnList = "source_system"),
    @Index(name = "idx_cdr_empi_link_source_id", columnList = "source_patient_id"),
    @Index(name = "idx_cdr_empi_link_status", columnList = "link_status")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_empi_source", columnNames = {"empi", "source_system", "source_patient_id"})
})
public class CdrEmpiLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * EMPI号（统一患者主索引）
     */
    @Column(name = "empi", length = 50, nullable = false)
    private String empi;

    /**
     * 来源系统编码
     */
    @Column(name = "source_system", length = 50, nullable = false)
    private String sourceSystem;

    /**
     * 来源系统患者ID
     */
    @Column(name = "source_patient_id", length = 50, nullable = false)
    private String sourcePatientId;

    /**
     * 来源系统患者姓名
     */
    @Column(name = "source_patient_name", length = 100)
    private String sourcePatientName;

    /**
     * 来源系统身份证号
     */
    @Column(name = "source_id_card", length = 18)
    private String sourceIdCard;

    /**
     * 关联状态：active/inactive
     */
    @Column(name = "link_status", length = 20)
    private String linkStatus = "active";

    /**
     * 关联置信度（0-100）
     */
    @Column(name = "confidence_score")
    private Integer confidenceScore;

    /**
     * 关联类型：auto/manual
     */
    @Column(name = "link_type", length = 20)
    private String linkType;

    /**
     * 关联时间
     */
    @Column(name = "linked_at")
    private LocalDateTime linkedAt;

    /**
     * 关联操作人
     */
    @Column(name = "linked_by", length = 50)
    private String linkedBy;

    /**
     * 最后验证时间
     */
    @Column(name = "last_verified_at")
    private LocalDateTime lastVerifiedAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (linkStatus == null) linkStatus = "active";
        if (linkedAt == null) linkedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
