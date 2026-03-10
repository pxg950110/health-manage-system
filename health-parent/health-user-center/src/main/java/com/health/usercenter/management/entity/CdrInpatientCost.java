package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 住院费用实体
 */
@Data
@Entity
@Table(name = "cdr_inpatient_cost")
public class CdrInpatientCost {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "admission_id", length = 50)
    private String admissionId;
    
    @Column(length = 50)
    private String empi;
    
    @Column(name = "patient_name", length = 100)
    private String patientName;
    
    @Column(name = "admission_date")
    private LocalDate admissionDate;
    
    @Column(name = "discharge_date")
    private LocalDate dischargeDate;
    
    @Column(name = "dept_code", length = 50)
    private String deptCode;
    
    @Column(name = "dept_name", length = 200)
    private String deptName;
    
    @Column(name = "bed_fee", precision = 10, scale = 2)
    private BigDecimal bedFee;
    
    @Column(name = "nursing_fee", precision = 10, scale = 2)
    private BigDecimal nursingFee;
    
    @Column(name = "examination_fee", precision = 10, scale = 2)
    private BigDecimal examinationFee;
    
    @Column(name = "lab_fee", precision = 10, scale = 2)
    private BigDecimal labFee;
    
    @Column(name = "surgery_fee", precision = 10, scale = 2)
    private BigDecimal surgeryFee;
    
    @Column(name = "medicine_fee", precision = 10, scale = 2)
    private BigDecimal medicineFee;
    
    @Column(name = "treatment_fee", precision = 10, scale = 2)
    private BigDecimal treatmentFee;
    
    @Column(name = "material_fee", precision = 10, scale = 2)
    private BigDecimal materialFee;
    
    @Column(name = "anesthesia_fee", precision = 10, scale = 2)
    private BigDecimal anesthesiaFee;
    
    @Column(name = "other_fee", precision = 10, scale = 2)
    private BigDecimal otherFee;
    
    @Column(name = "total_fee", precision = 12, scale = 2)
    private BigDecimal totalFee;
    
    @Column(name = "hospital_days")
    private Integer hospitalDays;
    
    @Column(name = "pay_type", length = 50)
    private String payType;
    
    @Column(name = "insurance_pay", precision = 12, scale = 2)
    private BigDecimal insurancePay;
    
    @Column(name = "self_pay", precision = 12, scale = 2)
    private BigDecimal selfPay;
    
    @Column(name = "org_code", length = 50)
    private String orgCode;
    
    @Column(name = "org_name", length = 200)
    private String orgName;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

