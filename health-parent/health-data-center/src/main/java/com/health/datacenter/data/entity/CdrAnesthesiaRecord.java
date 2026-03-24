package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * CDR麻醉记录实体
 * 记录手术麻醉相关信息
 */
@Data
@Entity
@Table(name = "cdr_anesthesia_record", indexes = {
    @Index(name = "idx_cdr_anesthesia_surgery", columnList = "surgery_id"),
    @Index(name = "idx_cdr_anesthesia_empi", columnList = "empi"),
    @Index(name = "idx_cdr_anesthesia_patient", columnList = "patient_id"),
    @Index(name = "idx_cdr_anesthesia_method", columnList = "anesthesia_method"),
    @Index(name = "idx_cdr_anesthesia_start", columnList = "anesthesia_start_time")
})
public class CdrAnesthesiaRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "surgery_id", length = 50)
    private String surgeryId;

    @Column(name = "empi", length = 50)
    private String empi;

    @Column(name = "patient_id", length = 50)
    private String patientId;

    /**
     * 麻醉开始时间
     */
    @Column(name = "anesthesia_start_time")
    private LocalDateTime anesthesiaStartTime;

    /**
     * 麻醉结束时间
     */
    @Column(name = "anesthesia_end_time")
    private LocalDateTime anesthesiaEndTime;

    /**
     * 麻醉方式
     */
    @Column(name = "anesthesia_method", length = 50)
    private String anesthesiaMethod;

    /**
     * 麻醉医师
     */
    @Column(name = "anesthesia_doctor", length = 50)
    private String anesthesiaDoctor;

    /**
     * 麻醉医师工号
     */
    @Column(name = "anesthesia_doctor_code", length = 20)
    private String anesthesiaDoctorCode;

    /**
     * ASA分级：I/II/III/IV/V/VI
     */
    @Column(name = "asa_grade", length = 10)
    private String asaGrade;

    /**
     * 麻醉风险等级
     */
    @Column(name = "anesthesia_risk", length = 20)
    private String anesthesiaRisk;

    /**
     * 麻醉用药
     */
    @Column(name = "anesthesia_drugs", columnDefinition = "TEXT")
    private String anesthesiaDrugs;

    /**
     * 麻醉剂量
     */
    @Column(name = "anesthesia_dosage", columnDefinition = "TEXT")
    private String anesthesiaDosage;

    /**
     * 术中监测记录
     */
    @Column(name = "intraoperative_monitoring", columnDefinition = "TEXT")
    private String intraoperativeMonitoring;

    /**
     * 麻醉并发症
     */
    @Column(name = "anesthesia_complications", columnDefinition = "TEXT")
    private String anesthesiaComplications;

    /**
     * 术后镇痛方案
     */
    @Column(name = "postoperative_analgesia", columnDefinition = "TEXT")
    private String postoperativeAnalgesia;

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
