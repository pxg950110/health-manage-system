package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "dict_department")
public class DictDepartment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dept_code", unique = true, nullable = false, length = 50)
    private String deptCode;

    @Column(name = "dept_name", nullable = false, length = 100)
    private String deptName;

    @Column(name = "dept_alias", length = 200)
    private String deptAlias;

    @Column(name = "parent_id")
    private Long parentId;

    @Column(name = "dept_type", length = 20)
    private String deptType;

    @Column(name = "dept_category", length = 50)
    private String deptCategory;

    @Column(name = "is_clinical")
    private Boolean isClinical;

    @Column(name = "is_inpatient")
    private Boolean isInpatient;

    @Column(name = "is_outpatient")
    private Boolean isOutpatient;

    @Column(name = "bed_count")
    private Integer bedCount;

    @Column(length = 200)
    private String location;

    @Column(length = 50)
    private String phone;

    @Column(columnDefinition = "TEXT")
    private String introduction;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "is_system")
    private Boolean isSystem = false;

    @Column(name = "is_active")
    private Boolean isActive = true;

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
    public String getDeptCode() { return deptCode; }
    public void setDeptCode(String deptCode) { this.deptCode = deptCode; }
    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    public String getDeptAlias() { return deptAlias; }
    public void setDeptAlias(String deptAlias) { this.deptAlias = deptAlias; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public String getDeptType() { return deptType; }
    public void setDeptType(String deptType) { this.deptType = deptType; }
    public String getDeptCategory() { return deptCategory; }
    public void setDeptCategory(String deptCategory) { this.deptCategory = deptCategory; }
    public Boolean getIsClinical() { return isClinical; }
    public void setIsClinical(Boolean isClinical) { this.isClinical = isClinical; }
    public Boolean getIsInpatient() { return isInpatient; }
    public void setIsInpatient(Boolean isInpatient) { this.isInpatient = isInpatient; }
    public Boolean getIsOutpatient() { return isOutpatient; }
    public void setIsOutpatient(Boolean isOutpatient) { this.isOutpatient = isOutpatient; }
    public Integer getBedCount() { return bedCount; }
    public void setBedCount(Integer bedCount) { this.bedCount = bedCount; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getIntroduction() { return introduction; }
    public void setIntroduction(String introduction) { this.introduction = introduction; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public Boolean getIsSystem() { return isSystem; }
    public void setIsSystem(Boolean isSystem) { this.isSystem = isSystem; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

