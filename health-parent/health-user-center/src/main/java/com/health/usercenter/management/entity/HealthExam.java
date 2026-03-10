package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 体检主表实体
 */
@Data
@Getter
@Setter
@Entity
@Table(name = "health_exam")
public class HealthExam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exam_no", unique = true, nullable = false, length = 50)
    private String examNo;

    @Column(name = "patient_id")
    private Long patientId;

    @Column(name = "empi_id", nullable = false)
    private Long empiId;

    @Column(name = "empi", length = 50)
    private String empi;

    @Column(name = "exam_type", length = 50)
    private String examType;

    @Column(name = "exam_date", nullable = false)
    private LocalDate examDate;

    @Column(name = "exam_org", length = 200)
    private String examOrg;

    @Column(name = "exam_org_code", length = 50)
    private String examOrgCode;

    @Column(name = "total_price", precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Column(name = "total_score", precision = 5, scale = 2)
    private BigDecimal totalScore;

    @Column(name = "health_assessment", columnDefinition = "TEXT")
    private String healthAssessment;

    @Column(name = "suggestions", columnDefinition = "TEXT")
    private String suggestions;

    @Column(name = "suggestion", columnDefinition = "TEXT")
    private String suggestion;

    @Column(name = "conclusion", columnDefinition = "TEXT")
    private String conclusion;

    @Column(name = "examiner", length = 100)
    private String examiner;

    @Column(name = "examiner_id")
    private Long examinerId;

    @Column(name = "reviewer", length = 100)
    private String reviewer;

    @Column(name = "reviewer_id")
    private Long reviewerId;

    @Column(name = "review_time")
    private LocalDateTime reviewTime;

    @Column(name = "status", length = 20)
    private String status = "completed";

    @Column(name = "created_at")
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

