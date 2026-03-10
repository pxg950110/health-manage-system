package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR处方药品明细表
 * 记录处方中的药品详细信息
 */
@Data
@Entity
@Table(name = "cdr_prescription_item", indexes = {
    @Index(name = "idx_cdr_prescription_item_prescription", columnList = "prescription_id"),
    @Index(name = "idx_cdr_prescription_item_drug", columnList = "drug_code"),
    @Index(name = "idx_cdr_prescription_item_patient", columnList = "patient_id"),
    @Index(name = "idx_cdr_prescription_item_date", columnList = "prescription_date"),
    @Index(name = "idx_cdr_prescription_item_atc", columnList = "atc_code")
})
public class CdrPrescriptionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "item_id", unique = true, nullable = false, length = 50)
    private String itemId;

    @Column(name = "prescription_id", nullable = false, length = 50)
    private String prescriptionId;

    @Column(name = "patient_id", nullable = false, length = 50)
    private String patientId;

    @Column(name = "drug_code", nullable = false, length = 50)
    private String drugCode;

    @Column(name = "drug_name", nullable = false, length = 200)
    private String drugName;

    @Column(name = "generic_name", length = 200)
    private String genericName;

    @Column(name = "specification", length = 100)
    private String specification;

    @Column(name = "dosage_form", length = 50)
    private String dosageForm;

    @Column(name = "single_dose", length = 50)
    private String singleDose;

    @Column(name = "dose_unit", length = 20)
    private String doseUnit;

    @Column(name = "usage", length = 50)
    private String usage;

    @Column(name = "usage_instruction", length = 200)
    private String usageInstruction;

    @Column(name = "frequency", length = 50)
    private String frequency;

    @Column(name = "frequency_code", length = 20)
    private String frequencyCode;

    @Column(name = "daily_times")
    private Integer dailyTimes;

    @Column(name = "duration_days")
    private Integer durationDays;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "quantity_unit", length = 20)
    private String quantityUnit;

    @Column(name = "unit_price", precision = 10, scale = 4)
    private BigDecimal unitPrice;

    @Column(name = "amount", precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "drug_category", length = 50)
    private String drugCategory;

    @Column(name = "is_expensive")
    private Boolean isExpensive;

    @Column(name = "is_narcotic")
    private Boolean isNarcotic;

    @Column(name = "is_psychotropic")
    private Boolean isPsychotropic;

    @Column(name = "is_antibiotic")
    private Boolean isAntibiotic;

    @Column(name = "dispensed_quantity")
    private Integer dispensedQuantity;

    @Column(name = "dispensed_time")
    private LocalDateTime dispensedTime;

    @Column(name = "remark", length = 200)
    private String remark;

    @Column(name = "atc_code", length = 20)
    private String atcCode;

    @Column(name = "prescription_date")
    private LocalDate prescriptionDate;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "is_long_term")
    private Boolean isLongTerm;

    @Column(name = "deleted")
    private Boolean deleted;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (deleted == null) {
            deleted = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
