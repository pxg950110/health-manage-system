package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "patient_tags")
public class PatientTag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "patient_id", nullable = false)
    private Long patientId;
    @Column(name = "empi_id")
    private Long empiId;
    @Column(name = "tag_id", nullable = false)
    private Long tagId;
    @Column(name = "tag_value_id")
    private Long tagValueId;
    @Column(name = "source_type", length = 20)
    private String sourceType;
    @Column(name = "tag_source", length = 20)
    private String tagSource;
    @Column(name = "source_rule_id")
    private Long sourceRuleId;
    @Column(name = "confidence")
    private java.math.BigDecimal confidence;
    @Column(name = "is_manual")
    private Boolean isManual = true;
    @Column(name = "is_current")
    private Boolean isCurrent = true;
    @Column(name = "effective_start")
    private LocalDateTime effectiveStart;
    @Column(name = "effective_end")
    private LocalDateTime effectiveEnd;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @PrePersist
    protected void onCreate() { 
        createdAt = LocalDateTime.now(); 
        if (isCurrent == null) isCurrent = true;
        if (effectiveStart == null) effectiveStart = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public Long getEmpiId() { return empiId; }
    public void setEmpiId(Long empiId) { this.empiId = empiId; }
    public Long getTagId() { return tagId; }
    public void setTagId(Long tagId) { this.tagId = tagId; }
    public Long getTagValueId() { return tagValueId; }
    public void setTagValueId(Long tagValueId) { this.tagValueId = tagValueId; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public String getTagSource() { return tagSource; }
    public void setTagSource(String tagSource) { this.tagSource = tagSource; }
    public Long getSourceRuleId() { return sourceRuleId; }
    public void setSourceRuleId(Long sourceRuleId) { this.sourceRuleId = sourceRuleId; }
    public java.math.BigDecimal getConfidence() { return confidence; }
    public void setConfidence(java.math.BigDecimal confidence) { this.confidence = confidence; }
    public Boolean getIsManual() { return isManual; }
    public void setIsManual(Boolean isManual) { this.isManual = isManual; }
    public Boolean getIsCurrent() { return isCurrent; }
    public void setIsCurrent(Boolean isCurrent) { this.isCurrent = isCurrent; }
    public LocalDateTime getEffectiveStart() { return effectiveStart; }
    public void setEffectiveStart(LocalDateTime effectiveStart) { this.effectiveStart = effectiveStart; }
    public LocalDateTime getEffectiveEnd() { return effectiveEnd; }
    public void setEffectiveEnd(LocalDateTime effectiveEnd) { this.effectiveEnd = effectiveEnd; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

