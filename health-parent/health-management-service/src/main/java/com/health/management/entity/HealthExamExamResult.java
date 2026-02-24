package com.health.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "health_exam_exam_results")
public class HealthExamExamResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "exam_id", nullable = false)
    private Long examId;
    @Column(name = "exam_item_code", length = 50)
    private String examItemCode;
    @Column(name = "exam_item_name", length = 200)
    private String examItemName;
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
    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }
    public String getExamItemCode() { return examItemCode; }
    public void setExamItemCode(String examItemCode) { this.examItemCode = examItemCode; }
    public String getExamItemName() { return examItemName; }
    public void setExamItemName(String examItemName) { this.examItemName = examItemName; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public Boolean getIsAbnormal() { return isAbnormal; }
    public void setIsAbnormal(Boolean isAbnormal) { this.isAbnormal = isAbnormal; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
