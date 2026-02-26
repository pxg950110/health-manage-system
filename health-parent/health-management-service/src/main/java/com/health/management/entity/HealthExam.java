package com.health.management.entity;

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
@Table(name = "health_exams")
public class HealthExam {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "exam_no", unique = true, length = 50)
    private String examNo;
    
    @Column(name = "patient_id")
    private Long patientId;
    
    @Column(length = 50)
    private String empi;
    
    @Column(name = "exam_type", length = 50)
    private String examType;
    
    @Column(name = "exam_date")
    private LocalDate examDate;
    
    @Column(name = "exam_org", length = 200)
    private String examOrg;
    
    @Column(name = "exam_org_code", length = 50)
    private String examOrgCode;
    
    @Column(length = 100)
    private String examiner;
    
    @Column(length = 20)
    private String status = "completed";
    
    @Column(name = "total_score", precision = 5, scale = 2)
    private BigDecimal totalScore;
    
    @Column(name = "health_assessment", columnDefinition = "TEXT")
    private String healthAssessment;
    
    @Column(columnDefinition = "TEXT")
    private String suggestions;
    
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
