package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 患者过敏史实体类
 */
@Entity
@Table(name = "patient_allergy")
public class PatientAllergy {

    /**
     * 过敏原类型枚举
     */
    public enum AllergenType {
        DRUG("drug", "药物"),
        FOOD("food", "食物"),
        ENVIRONMENTAL("environmental", "环境"),
        OTHER("other", "其他");

        private final String code;
        private final String description;

        AllergenType(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() { return code; }
        public String getDescription() { return description; }

        public static AllergenType fromCode(String code) {
            for (AllergenType type : values()) {
                if (type.code.equalsIgnoreCase(code)) {
                    return type;
                }
            }
            return OTHER;
        }
    }

    /**
     * 严重程度枚举
     */
    public enum Severity {
        MILD("mild", "轻度"),
        MODERATE("moderate", "中度"),
        SEVERE("severe", "重度");

        private final String code;
        private final String description;

        Severity(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() { return code; }
        public String getDescription() { return description; }

        public static Severity fromCode(String code) {
            for (Severity severity : values()) {
                if (severity.code.equalsIgnoreCase(code)) {
                    return severity;
                }
            }
            return MILD;
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "allergen_type", nullable = false, length = 50)
    private String allergenType;

    @Column(name = "allergen_name", nullable = false, length = 200)
    private String allergenName;

    @Column(name = "allergen_code", length = 50)
    private String allergenCode;

    @Column(name = "severity", nullable = false, length = 20)
    private String severity;

    @Column(name = "reaction_symptoms", columnDefinition = "TEXT")
    private String reactionSymptoms;

    @Column(name = "first_occurrence_date")
    private LocalDate firstOccurrenceDate;

    @Column(name = "last_occurrence_date")
    private LocalDate lastOccurrenceDate;

    @Column(name = "confirmed_method", length = 100)
    private String confirmedMethod;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "is_active")
    private Boolean isActive = true;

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

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getAllergenType() { return allergenType; }
    public void setAllergenType(String allergenType) { this.allergenType = allergenType; }

    public String getAllergenName() { return allergenName; }
    public void setAllergenName(String allergenName) { this.allergenName = allergenName; }

    public String getAllergenCode() { return allergenCode; }
    public void setAllergenCode(String allergenCode) { this.allergenCode = allergenCode; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getReactionSymptoms() { return reactionSymptoms; }
    public void setReactionSymptoms(String reactionSymptoms) { this.reactionSymptoms = reactionSymptoms; }

    public LocalDate getFirstOccurrenceDate() { return firstOccurrenceDate; }
    public void setFirstOccurrenceDate(LocalDate firstOccurrenceDate) { this.firstOccurrenceDate = firstOccurrenceDate; }

    public LocalDate getLastOccurrenceDate() { return lastOccurrenceDate; }
    public void setLastOccurrenceDate(LocalDate lastOccurrenceDate) { this.lastOccurrenceDate = lastOccurrenceDate; }

    public String getConfirmedMethod() { return confirmedMethod; }
    public void setConfirmedMethod(String confirmedMethod) { this.confirmedMethod = confirmedMethod; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
