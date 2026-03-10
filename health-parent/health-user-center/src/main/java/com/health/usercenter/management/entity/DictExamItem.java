package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "dict_exam_items")
public class DictExamItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exam_code", unique = true, nullable = false, length = 50)
    private String examCode;

    @Column(name = "exam_name", nullable = false, length = 200)
    private String examName;

    @Column(name = "exam_name_en", length = 200)
    private String examNameEn;

    @Column(name = "exam_category", length = 50)
    private String examCategory;

    @Column(name = "exam_subcategory", length = 50)
    private String examSubcategory;

    @Column(name = "exam_part", length = 100)
    private String examPart;

    @Column(name = "exam_class", length = 50)
    private String examClass;

    @Column(name = "exam_type", length = 50)
    private String examType;

    @Column(name = "exam_item_type", length = 50)
    private String examItemType;

    @Column(name = "exam_method", length = 50)
    private String examMethod;

    @Column(name = "body_part", length = 100)
    private String bodyPart;

    @Column(name = "specimen_type", length = 50)
    private String specimenType;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "report_template", columnDefinition = "TEXT")
    private String reportTemplate;

    @Column(name = "required_preparation", columnDefinition = "TEXT")
    private String requiredPreparation;

    @Column(columnDefinition = "TEXT")
    private String contraindication;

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
    public String getExamCode() { return examCode; }
    public void setExamCode(String examCode) { this.examCode = examCode; }
    public String getExamName() { return examName; }
    public void setExamName(String examName) { this.examName = examName; }
    public String getExamNameEn() { return examNameEn; }
    public void setExamNameEn(String examNameEn) { this.examNameEn = examNameEn; }
    public String getExamCategory() { return examCategory; }
    public void setExamCategory(String examCategory) { this.examCategory = examCategory; }
    public String getExamSubcategory() { return examSubcategory; }
    public void setExamSubcategory(String examSubcategory) { this.examSubcategory = examSubcategory; }
    public String getExamPart() { return examPart; }
    public void setExamPart(String examPart) { this.examPart = examPart; }
    public String getExamClass() { return examClass; }
    public void setExamClass(String examClass) { this.examClass = examClass; }
    public String getExamType() { return examType; }
    public void setExamType(String examType) { this.examType = examType; }
    public String getExamItemType() { return examItemType; }
    public void setExamItemType(String examItemType) { this.examItemType = examItemType; }
    public String getExamMethod() { return examMethod; }
    public void setExamMethod(String examMethod) { this.examMethod = examMethod; }
    public String getBodyPart() { return bodyPart; }
    public void setBodyPart(String bodyPart) { this.bodyPart = bodyPart; }
    public String getSpecimenType() { return specimenType; }
    public void setSpecimenType(String specimenType) { this.specimenType = specimenType; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getReportTemplate() { return reportTemplate; }
    public void setReportTemplate(String reportTemplate) { this.reportTemplate = reportTemplate; }
    public String getRequiredPreparation() { return requiredPreparation; }
    public void setRequiredPreparation(String requiredPreparation) { this.requiredPreparation = requiredPreparation; }
    public String getContraindication() { return contraindication; }
    public void setContraindication(String contraindication) { this.contraindication = contraindication; }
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

