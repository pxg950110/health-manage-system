package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR检查报告表
 * 记录检查报告信息（如CT、MRI、X光等报告）
 */
@Data
@Entity
@Table(name = "cdr_exam_report", indexes = {
    @Index(name = "idx_cdr_exam_report_patient", columnList = "patient_id"),
    @Index(name = "idx_cdr_exam_report_order", columnList = "order_id"),
    @Index(name = "idx_cdr_exam_report_date", columnList = "report_date"),
    @Index(name = "idx_cdr_exam_report_no", columnList = "report_no")
})
public class CdrExamReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_id", unique = true, nullable = false, length = 50)
    private String reportId;

    @Column(name = "patient_id", nullable = false, length = 50)
    private String patientId;

    @Column(name = "order_id", length = 50)
    private String orderId;

    @Column(name = "report_no", length = 50)
    private String reportNo;

    @Column(name = "report_date")
    private LocalDate reportDate;

    @Column(name = "exam_type", length = 50)
    private String examType;

    @Column(name = "exam_part", length = 200)
    private String examPart;

    @Column(name = "clinical_info", columnDefinition = "TEXT")
    private String clinicalInfo;

    @Column(name = "report_text", columnDefinition = "TEXT")
    private String reportText;

    @Column(name = "impression", columnDefinition = "TEXT")
    private String impression;

    @Column(name = "report_status", length = 20)
    private String reportStatus;

    @Column(name = "review_doctor", length = 100)
    private String reviewDoctor;

    @Column(name = "review_time")
    private LocalDateTime reviewTime;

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
