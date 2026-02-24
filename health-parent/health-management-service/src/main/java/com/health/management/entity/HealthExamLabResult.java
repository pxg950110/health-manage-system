package com.health.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "health_exam_lab_results")
public class HealthExamLabResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "exam_id", nullable = false)
    private Long examId;
    @Column(name = "lab_item_code", length = 50)
    private String labItemCode;
    @Column(name = "lab_item_name", length = 200)
    private String labItemName;
    @Column(length = 50)
    private String value;
    @Column(length = 50)
    private String unit;
    @Column(name = "reference_range", length = 100)
    private String referenceRange;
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
    public String getLabItemCode() { return labItemCode; }
    public void setLabItemCode(String labItemCode) { this.labItemCode = labItemCode; }
    public String getLabItemName() { return labItemName; }
    public void setLabItemName(String labItemName) { this.labItemName = labItemName; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getReferenceRange() { return referenceRange; }
    public void setReferenceRange(String referenceRange) { this.referenceRange = referenceRange; }
    public Boolean getIsAbnormal() { return isAbnormal; }
    public void setIsAbnormal(Boolean isAbnormal) { this.isAbnormal = isAbnormal; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
