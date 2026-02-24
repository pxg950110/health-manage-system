package com.health.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "empi_merge_log")
public class EmpiMergeLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "master_empi_id", nullable = false, length = 50)
    private String masterEmpiId;
    @Column(name = "merged_empi_id", nullable = false, length = 50)
    private String mergedEmpiId;
    @Column(name = "merge_reason", columnDefinition = "TEXT")
    private String mergeReason;
    @Column(name = "merged_at")
    private LocalDateTime mergedAt;
    @Column(name = "merged_by")
    private Long mergedBy;
    @PrePersist
    protected void onCreate() { mergedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMasterEmpiId() { return masterEmpiId; }
    public void setMasterEmpiId(String masterEmpiId) { this.masterEmpiId = masterEmpiId; }
    public String getMergedEmpiId() { return mergedEmpiId; }
    public void setMergedEmpiId(String mergedEmpiId) { this.mergedEmpiId = mergedEmpiId; }
    public String getMergeReason() { return mergeReason; }
    public void setMergeReason(String mergeReason) { this.mergeReason = mergeReason; }
    public LocalDateTime getMergedAt() { return mergedAt; }
    public void setMergedAt(LocalDateTime mergedAt) { this.mergedAt = mergedAt; }
    public Long getMergedBy() { return mergedBy; }
    public void setMergedBy(Long mergedBy) { this.mergedBy = mergedBy; }
}
