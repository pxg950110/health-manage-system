package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "dict_lab_items")
public class DictLabItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lab_code", unique = true, nullable = false, length = 50)
    private String labCode;

    @Column(name = "loinc_code", length = 50)
    private String loincCode;

    @Column(name = "lab_name", nullable = false, length = 200)
    private String labName;

    @Column(name = "lab_name_en", length = 200)
    private String labNameEn;

    @Column(name = "lab_category", length = 50)
    private String labCategory;

    @Column(name = "lab_subcategory", length = 50)
    private String labSubcategory;

    @Column(name = "specimen_type", length = 50)
    private String specimenType;

    @Column(name = "specimen_volume", length = 50)
    private String specimenVolume;

    @Column(name = "container_type", length = 50)
    private String containerType;

    @Column(name = "storage_condition", length = 100)
    private String storageCondition;

    @Column(name = "test_method", length = 100)
    private String testMethod;

    @Column(name = "unit", length = 50)
    private String unit;

    @Column(name = "ref_range_male", length = 100)
    private String refRangeMale;

    @Column(name = "ref_range_female", length = 100)
    private String refRangeFemale;

    @Column(name = "ref_range_child", length = 100)
    private String refRangeChild;

    @Column(name = "panic_low", length = 50)
    private String panicLow;

    @Column(name = "panic_high", length = 50)
    private String panicHigh;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "tat")
    private Integer tat;

    @Column(name = "clinical_significance", columnDefinition = "TEXT")
    private String clinicalSignificance;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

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

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLabCode() { return labCode; }
    public void setLabCode(String labCode) { this.labCode = labCode; }
    public String getLoincCode() { return loincCode; }
    public void setLoincCode(String loincCode) { this.loincCode = loincCode; }
    public String getLabName() { return labName; }
    public void setLabName(String labName) { this.labName = labName; }
    public String getLabNameEn() { return labNameEn; }
    public void setLabNameEn(String labNameEn) { this.labNameEn = labNameEn; }
    public String getLabCategory() { return labCategory; }
    public void setLabCategory(String labCategory) { this.labCategory = labCategory; }
    public String getLabSubcategory() { return labSubcategory; }
    public void setLabSubcategory(String labSubcategory) { this.labSubcategory = labSubcategory; }
    public String getSpecimenType() { return specimenType; }
    public void setSpecimenType(String specimenType) { this.specimenType = specimenType; }
    public String getSpecimenVolume() { return specimenVolume; }
    public void setSpecimenVolume(String specimenVolume) { this.specimenVolume = specimenVolume; }
    public String getContainerType() { return containerType; }
    public void setContainerType(String containerType) { this.containerType = containerType; }
    public String getStorageCondition() { return storageCondition; }
    public void setStorageCondition(String storageCondition) { this.storageCondition = storageCondition; }
    public String getTestMethod() { return testMethod; }
    public void setTestMethod(String testMethod) { this.testMethod = testMethod; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getRefRangeMale() { return refRangeMale; }
    public void setRefRangeMale(String refRangeMale) { this.refRangeMale = refRangeMale; }
    public String getRefRangeFemale() { return refRangeFemale; }
    public void setRefRangeFemale(String refRangeFemale) { this.refRangeFemale = refRangeFemale; }
    public String getRefRangeChild() { return refRangeChild; }
    public void setRefRangeChild(String refRangeChild) { this.refRangeChild = refRangeChild; }
    public String getPanicLow() { return panicLow; }
    public void setPanicLow(String panicLow) { this.panicLow = panicLow; }
    public String getPanicHigh() { return panicHigh; }
    public void setPanicHigh(String panicHigh) { this.panicHigh = panicHigh; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getTat() { return tat; }
    public void setTat(Integer tat) { this.tat = tat; }
    public String getClinicalSignificance() { return clinicalSignificance; }
    public void setClinicalSignificance(String clinicalSignificance) { this.clinicalSignificance = clinicalSignificance; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

