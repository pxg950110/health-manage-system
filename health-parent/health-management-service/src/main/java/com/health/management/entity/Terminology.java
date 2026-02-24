package com.health.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "terminologies")
public class Terminology {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "category_id")
    private Long categoryId;
    @Column(length = 50)
    private String code;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(length = 50)
    private String code;
    @Column(name = "english_name", length = 200)
    private String englishName;
    @Column(length = 50)
    private String abbreviation;
    @Column(columnDefinition = "TEXT")
    private String definition;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(name = "icd_code", length = 20)
    private String icdCode;
    @Column(name = "snomed_ct_id", length = 50)
    private String snomedCtId;
    @Column(name = "loinc_code", length = 50)
    private String loincCode;
    @Column(columnDefinition = "jsonb")
    private String synonyms;
    @Column(columnDefinition = "jsonb")
    private String relatedTerms;
    @Column(columnDefinition = "jsonb")
    private String attributes;
    @Column(name = "is_standard")
    private Boolean isStandard = false;
    @Column(name = "is_active")
    private Boolean isActive = true;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }
    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getEnglishName() { return englishName; }
    public void setEnglishName(String englishName) { this.englishName = englishName; }
    public String getAbbreviation() { return abbreviation; }
    public void setAbbreviation(String abbreviation) { this.abbreviation = abbreviation; }
    public String getDefinition() { return definition; }
    public void setDefinition(String definition) { this.definition = definition; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getIcdCode() { return icdCode; }
    public void setIcdCode(String icdCode) { this.icdCode = icdCode; }
    public String getSnomedCtId() { return snomedCtId; }
    public void setSnomedCtId(String snomedCtId) { this.snomedCtId = snomedCtId; }
    public String getLoincCode() { return loincCode; }
    public void setLoincCode(String loincCode) { this.loincCode = loincCode; }
    public String getSynonyms() { return synonyms; }
    public void setSynonyms(String synonyms) { this.synonyms = synonyms; }
    public String getRelatedTerms() { return relatedTerms; }
    public void setRelatedTerms(String relatedTerms) { this.relatedTerms = relatedTerms; }
    public String getAttributes() { return attributes; }
    public void setAttributes(String attributes) { this.attributes = attributes; }
    public Boolean getIsStandard() { return isStandard; }
    public void setIsStandard(Boolean isStandard) { this.isStandard = isStandard; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
