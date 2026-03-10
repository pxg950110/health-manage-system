package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "dict_operation_icd9")
public class DictOperationIcd9 {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "op_code", nullable = false, length = 20)
    private String opCode;

    @Column(name = "code", insertable = false, updatable = false)
    private String code;

    @Column(name = "op_name", nullable = false, length = 500)
    private String opName;

    @Column(name = "op_name_en", length = 500)
    private String opNameEn;

    @Column(length = 10)
    private String chapter;

    @Column(length = 50)
    private String category;

    @Column(name = "parent_code", length = 20)
    private String parentCode;

    @Column(name = "op_level", length = 20)
    private String opLevel;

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
    public String getOpCode() { return opCode; }
    public void setOpCode(String opCode) { this.opCode = opCode; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getOpName() { return opName; }
    public void setOpName(String opName) { this.opName = opName; }
    public String getOpNameEn() { return opNameEn; }
    public void setOpNameEn(String opNameEn) { this.opNameEn = opNameEn; }
    public String getChapter() { return chapter; }
    public void setChapter(String chapter) { this.chapter = chapter; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getParentCode() { return parentCode; }
    public void setParentCode(String parentCode) { this.parentCode = parentCode; }
    public String getOpLevel() { return opLevel; }
    public void setOpLevel(String opLevel) { this.opLevel = opLevel; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

