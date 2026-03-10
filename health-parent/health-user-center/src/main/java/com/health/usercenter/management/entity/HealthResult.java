package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "health_results")
public class HealthResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "patient_id", nullable = false)
    private Long patientId;
    @Column(name = "exam_id")
    private Long examId;
    @Column(name = "result_type", length = 50)
    private String resultType;
    @Column(name = "result_date")
    private java.time.LocalDate resultDate;
    @Column(columnDefinition = "TEXT")
    private String result;
    @Column(name = "is_abnormal")
    private Boolean isAbnormal = false;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }
    public String getResultType() { return resultType; }
    public void setResultType(String resultType) { this.resultType = resultType; }
    public java.time.LocalDate getResultDate() { return resultDate; }
    public void setResultDate(java.time.LocalDate resultDate) { this.resultDate = resultDate; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public Boolean getIsAbnormal() { return isAbnormal; }
    public void setIsAbnormal(Boolean isAbnormal) { this.isAbnormal = isAbnormal; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

