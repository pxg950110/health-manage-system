package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "follow_up_records")
public class FollowUpRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chronic_record_id", nullable = false)
    private Long chronicRecordId;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    // 关联字段 - 用于显示患者信息
    @Transient
    private String patientName;

    @Transient
    private String patientNo;

    // 关联字段 - 用于显示疾病名称
    @Transient
    private String diseaseName;

    @Column(name = "follow_up_type", length = 50)
    private String followUpType;

    @Column(name = "follow_up_date")
    private LocalDateTime followUpDate;

    @Transient
    private Long followerId;

    @Column(columnDefinition = "TEXT")
    private String symptoms;

    @Column(columnDefinition = "jsonb")
    private String vitalSigns;

    @Column(name = "medication_compliance", length = 20)
    private String medicationCompliance;

    @Column(columnDefinition = "jsonb")
    private String lifestyle;

    @Transient
    private String labResults;

    @Column(name = "condition_assessment", length = 20)
    private String conditionAssessment;

    @Column(columnDefinition = "TEXT")
    private String intervention;

    @Column(name = "next_plan", columnDefinition = "TEXT")
    private String nextPlan;

    @Transient
    private LocalDateTime nextFollowUpDate;

    @Transient
    private String status;

    @Transient
    private String attachments;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Manual getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getChronicRecordId() { return chronicRecordId; }
    public void setChronicRecordId(Long chronicRecordId) { this.chronicRecordId = chronicRecordId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getFollowUpType() { return followUpType; }
    public void setFollowUpType(String followUpType) { this.followUpType = followUpType; }

    public LocalDateTime getFollowUpDate() { return followUpDate; }
    public void setFollowUpDate(LocalDateTime followUpDate) { this.followUpDate = followUpDate; }

    public Long getFollowerId() { return followerId; }
    public void setFollowerId(Long followerId) { this.followerId = followerId; }

    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }

    public String getVitalSigns() { return vitalSigns; }
    public void setVitalSigns(String vitalSigns) { this.vitalSigns = vitalSigns; }

    public String getMedicationCompliance() { return medicationCompliance; }
    public void setMedicationCompliance(String medicationCompliance) { this.medicationCompliance = medicationCompliance; }

    public String getLifestyle() { return lifestyle; }
    public void setLifestyle(String lifestyle) { this.lifestyle = lifestyle; }

    public String getLabResults() { return labResults; }
    public void setLabResults(String labResults) { this.labResults = labResults; }

    public String getConditionAssessment() { return conditionAssessment; }
    public void setConditionAssessment(String conditionAssessment) { this.conditionAssessment = conditionAssessment; }

    public String getIntervention() { return intervention; }
    public void setIntervention(String intervention) { this.intervention = intervention; }

    public String getNextPlan() { return nextPlan; }
    public void setNextPlan(String nextPlan) { this.nextPlan = nextPlan; }

    public LocalDateTime getNextFollowUpDate() { return nextFollowUpDate; }
    public void setNextFollowUpDate(LocalDateTime nextFollowUpDate) { this.nextFollowUpDate = nextFollowUpDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAttachments() { return attachments; }
    public void setAttachments(String attachments) { this.attachments = attachments; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // 关联字段的 getter 和 setter
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getPatientNo() { return patientNo; }
    public void setPatientNo(String patientNo) { this.patientNo = patientNo; }

    public String getDiseaseName() { return diseaseName; }
    public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }
}

