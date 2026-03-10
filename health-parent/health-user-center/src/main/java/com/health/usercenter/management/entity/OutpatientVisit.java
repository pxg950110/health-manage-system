package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 门诊就诊记录实体类
 * <p>
 * 用于记录患者的门诊就诊信息，包括：
 * <ul>
 *   <li>基本信息：就诊号、就诊日期、科室、医生</li>
 *   <li>病史信息：主诉、现病史、既往史</li>
 *   <li>诊断信息：诊断文本</li>
 *   <li>诊疗计划：治疗方案</li>
 * </ul>
 * </p>
 *
 * @author Health Management System
 * @since 1.0.0
 */
@Entity
@Table(name = "outpatient_visits")
@Data
public class OutpatientVisit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "visit_no", length = 50)
    private String visitNo;

    @Column(name = "visit_date")
    private java.time.LocalDate visitDate;

    @Column(name = "dept_code", length = 50)
    private String deptCode;

    @Column(name = "dept_name", length = 100)
    private String deptName;

    @Column(name = "doctor_id")
    private Long doctorId;

    @Column(name = "doctor_name", length = 100)
    private String doctorName;

    @Column(name = "visit_type", length = 20)
    private String visitType;

    @Column(columnDefinition = "TEXT")
    private String chiefComplaint;

    @Column(columnDefinition = "TEXT")
    private String presentIllness;

    /**
     * 既往史
     */
    @Column(name = "past_history", columnDefinition = "TEXT")
    private String pastHistory;

    /**
     * 体格检查
     */
    @Column(name = "physical_exam", columnDefinition = "TEXT")
    private String physicalExam;

    /**
     * 诊断文本
     */
    @Column(name = "diagnosis_text", columnDefinition = "TEXT")
    private String diagnosisText;

    /**
     * 治疗方案
     */
    @Column(name = "treatment_plan", columnDefinition = "TEXT")
    private String treatmentPlan;

    @Column(length = 20)
    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) status = "completed";
    }
}

