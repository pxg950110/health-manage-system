package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "dict_diagnosis_icd10")
public class DictDiagnosisIcd10 {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "icd_code", nullable = false, length = 20)
    private String icdCode;

    @Column(name = "code", insertable = false, updatable = false)
    private String code;

    @Column(name = "icd_name", nullable = false, length = 500)
    private String icdName;

    @Column(name = "icd_name_en", length = 500)
    private String icdNameEn;

    @Column(length = 10)
    private String chapter;

    @Column(length = 50)
    private String category;

    @Column(length = 50)
    private String subcategory;

    @Column(name = "parent_code", length = 20)
    private String parentCode;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @Column(nullable = false)
    private Integer status = 1;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIcdCode() { return icdCode; }
    public void setIcdCode(String icdCode) { this.icdCode = icdCode; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getIcdName() { return icdName; }
    public void setIcdName(String icdName) { this.icdName = icdName; }
    public String getIcdNameEn() { return icdNameEn; }
    public void setIcdNameEn(String icdNameEn) { this.icdNameEn = icdNameEn; }
    public String getChapter() { return chapter; }
    public void setChapter(String chapter) { this.chapter = chapter; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getSubcategory() { return subcategory; }
    public void setSubcategory(String subcategory) { this.subcategory = subcategory; }
    public String getParentCode() { return parentCode; }
    public void setParentCode(String parentCode) { this.parentCode = parentCode; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

