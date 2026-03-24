package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * CDR医保信息实体
 * 记录患者医保相关信息
 */
@Data
@Entity
@Table(name = "cdr_medical_insurance", indexes = {
    @Index(name = "idx_cdr_insurance_empi", columnList = "empi"),
    @Index(name = "idx_cdr_insurance_patient", columnList = "patient_id"),
    @Index(name = "idx_cdr_insurance_visit", columnList = "visit_id"),
    @Index(name = "idx_cdr_insurance_type", columnList = "insurance_type"),
    @Index(name = "idx_cdr_insurance_policy", columnList = "insurance_policy_no")
})
public class CdrMedicalInsurance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "empi", length = 50)
    private String empi;

    @Column(name = "patient_id", length = 50)
    private String patientId;

    @Column(name = "visit_id", length = 50)
    private String visitId;

    /**
     * 医保类型：城镇职工/城乡居民/新农合
     */
    @Column(name = "insurance_type", length = 20)
    private String insuranceType;

    /**
     * 医保卡号
     */
    @Column(name = "insurance_policy_no", length = 50)
    private String insurancePolicyNo;

    /**
     * 医保单位
     */
    @Column(name = "insurance_company", length = 100)
    private String insuranceCompany;

    /**
     * 付费方式
     */
    @Column(name = "payment_method", length = 20)
    private String paymentMethod;

    /**
     * 自付比例(%)
     */
    @Column(name = "self_pay_ratio", precision = 5, scale = 2)
    private BigDecimal selfPayRatio;

    /**
     * 来源系统
     */
    @Column(name = "source_system", length = 50)
    private String sourceSystem;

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
