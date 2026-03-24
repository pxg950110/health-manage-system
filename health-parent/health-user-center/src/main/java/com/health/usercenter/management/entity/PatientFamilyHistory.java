package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 患者家族史实体类
 */
@Entity
@Table(name = "patient_family_history")
public class PatientFamilyHistory {

    /**
     * 亲属关系枚举
     */
    public enum Relationship {
        FATHER("father", "父亲"),
        MOTHER("mother", "母亲"),
        BROTHER("brother", "兄弟"),
        SISTER("sister", "姐妹"),
        GRANDFATHER_PATERNAL("grandfather_paternal", "祖父"),
        GRANDMOTHER_PATERNAL("grandmother_paternal", "祖母"),
        GRANDFATHER_MATERNAL("grandfather_maternal", "外祖父"),
        GRANDMOTHER_MATERNAL("grandmother_maternal", "外祖母"),
        UNCLE("uncle", "叔伯/舅"),
        AUNT("aunt", "姑/姨"),
        COUSIN("cousin", "堂/表兄弟姐妹"),
        CHILD("child", "子女"),
        OTHER("other", "其他");

        private final String code;
        private final String description;

        Relationship(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() { return code; }
        public String getDescription() { return description; }

        public static Relationship fromCode(String code) {
            for (Relationship rel : values()) {
                if (rel.code.equalsIgnoreCase(code)) {
                    return rel;
                }
            }
            return OTHER;
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "relationship", nullable = false, length = 50)
    private String relationship;

    @Column(name = "relative_name", length = 100)
    private String relativeName;

    @Column(name = "disease_name", nullable = false, length = 200)
    private String diseaseName;

    @Column(name = "icd_code", length = 20)
    private String icdCode;

    @Column(name = "diagnosis_age")
    private Integer diagnosisAge;

    @Column(name = "is_deceased")
    private Boolean isDeceased = false;

    @Column(name = "death_age")
    private Integer deathAge;

    @Column(name = "death_cause", length = 200)
    private String deathCause;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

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

    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }

    public String getRelativeName() { return relativeName; }
    public void setRelativeName(String relativeName) { this.relativeName = relativeName; }

    public String getDiseaseName() { return diseaseName; }
    public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }

    public String getIcdCode() { return icdCode; }
    public void setIcdCode(String icdCode) { this.icdCode = icdCode; }

    public Integer getDiagnosisAge() { return diagnosisAge; }
    public void setDiagnosisAge(Integer diagnosisAge) { this.diagnosisAge = diagnosisAge; }

    public Boolean getIsDeceased() { return isDeceased; }
    public void setIsDeceased(Boolean isDeceased) { this.isDeceased = isDeceased; }

    public Integer getDeathAge() { return deathAge; }
    public void setDeathAge(Integer deathAge) { this.deathAge = deathAge; }

    public String getDeathCause() { return deathCause; }
    public void setDeathCause(String deathCause) { this.deathCause = deathCause; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
