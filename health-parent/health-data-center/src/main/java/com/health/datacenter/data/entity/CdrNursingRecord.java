package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR护理记录实体
 * 记录患者护理相关信息
 */
@Data
@Entity
@Table(name = "cdr_nursing_record", indexes = {
    @Index(name = "idx_cdr_nursing_empi", columnList = "empi"),
    @Index(name = "idx_cdr_nursing_patient", columnList = "patient_id"),
    @Index(name = "idx_cdr_nursing_visit", columnList = "visit_id"),
    @Index(name = "idx_cdr_nursing_date", columnList = "record_date"),
    @Index(name = "idx_cdr_nursing_level", columnList = "nursing_level")
})
public class CdrNursingRecord {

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
     * 记录日期
     */
    @Column(name = "record_date")
    private LocalDate recordDate;

    /**
     * 护理等级：特级/一级/二级/三级
     */
    @Column(name = "nursing_level", length = 20)
    private String nursingLevel;

    /**
     * 护理措施
     */
    @Column(name = "nursing_measures", columnDefinition = "TEXT")
    private String nursingMeasures;

    /**
     * 护理评估
     */
    @Column(name = "nursing_assessment", columnDefinition = "TEXT")
    private String nursingAssessment;

    /**
     * 责任护士
     */
    @Column(name = "nurse_name", length = 50)
    private String nurseName;

    /**
     * 护士工号
     */
    @Column(name = "nurse_code", length = 20)
    private String nurseCode;

    /**
     * 护理记录内容
     */
    @Column(name = "record_content", columnDefinition = "TEXT")
    private String recordContent;

    /**
     * 体征测量时间
     */
    @Column(name = "vital_sign_time")
    private LocalDateTime vitalSignTime;

    /**
     * 体温
     */
    @Column(name = "temperature", precision = 4, scale = 1)
    private Double temperature;

    /**
     * 脉搏
     */
    @Column(name = "pulse")
    private Integer pulse;

    /**
     * 呼吸
     */
    @Column(name = "respiration")
    private Integer respiration;

    /**
     * 收缩压
     */
    @Column(name = "systolic_bp")
    private Integer systolicBp;

    /**
     * 舒张压
     */
    @Column(name = "diastolic_bp")
    private Integer diastolicBp;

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
