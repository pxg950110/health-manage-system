package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * CDR手术记录实体
 */
@Data
@Entity
@Table(name = "cdr_surgery_record")
public class CdrSurgeryRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "empi", length = 50)
    private String empi;

    @Column(name = "visit_id", length = 50)
    private String visitId;

    @Column(name = "surgery_no", length = 50)
    private String surgeryNo;

    @Column(name = "surgery_date")
    private LocalDateTime surgeryDate;

    @Column(name = "surgery_name", length = 200)
    private String surgeryName;

    @Column(name = "surgery_code", length = 20)
    private String surgeryCode;

    @Column(name = "surgery_type", length = 50)
    private String surgeryType;

    @Column(name = "surgery_level", length = 20)
    private String surgeryLevel;

    @Column(name = "incision_type", length = 20)
    private String incisionType;

    @Column(name = "wound_healing", length = 20)
    private String woundHealing;

    @Column(name = "anesthesia_method", length = 50)
    private String anesthesiaMethod;

    @Column(name = "anesthesia_doctor", length = 50)
    private String anesthesiaDoctor;

    @Column(name = "surgeon", length = 50)
    private String surgeon;

    @Column(name = "first_assistant", length = 50)
    private String firstAssistant;

    @Column(name = "second_assistant", length = 50)
    private String secondAssistant;

    @Column(name = "surgery_duration")
    private Integer surgeryDuration;

    @Column(name = "intraoperative_blood_loss")
    private Integer intraoperativeBloodLoss;

    @Column(name = "intraoperative_blood_transfusion")
    private Integer intraoperativeBloodTransfusion;

    @Column(name = "preoperative_diagnosis", columnDefinition = "TEXT")
    private String preoperativeDiagnosis;

    @Column(name = "postoperative_diagnosis", columnDefinition = "TEXT")
    private String postoperativeDiagnosis;

    @Column(name = "surgery_findings", columnDefinition = "TEXT")
    private String surgeryFindings;

    @Column(name = "surgery_process", columnDefinition = "TEXT")
    private String surgeryProcess;

    @Column(name = "pathology_findings", columnDefinition = "TEXT")
    private String pathologyFindings;

    @Column(name = "implant_material", columnDefinition = "TEXT")
    private String implantMaterial;

    @Column(name = "surgery_outcome", length = 50)
    private String surgeryOutcome;

    @Column(name = "complication", columnDefinition = "TEXT")
    private String complication;

    @Column(name = "dept_code", length = 20)
    private String deptCode;

    @Column(name = "dept_name", length = 100)
    private String deptName;

    @Column(name = "operating_room", length = 50)
    private String operatingRoom;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

