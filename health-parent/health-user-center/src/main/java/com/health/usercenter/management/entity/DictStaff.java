package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

/**
 * 员工字典实体类
 * <p>
 * 用于记录系统中的员工/医护人员信息
 * </p>
 *
 * @author Health Management System
 * @since 1.0.0
 */
@Entity
@Table(name = "dict_staff")
@Data
@Getter
@Setter
public class DictStaff {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "staff_code", unique = true, nullable = false, length = 50)
    private String staffCode;

    @Column(name = "staff_name", nullable = false, length = 100)
    private String staffName;

    /**
     * 员工姓名（别名）
     */
    @Column(name = "name", length = 100)
    private String name;

    @Column(length = 10)
    private String gender;

    @Column(name = "dept_code", length = 50)
    private String deptCode;

    @Column(name = "dept_name", length = 100)
    private String deptName;

    /**
     * 部门ID
     */
    @Column(name = "department_id")
    private Long departmentId;

    @Column(length = 50)
    private String title;

    @Column(name = "title_level", length = 20)
    private String titleLevel;

    /**
     * 职位
     */
    @Column(name = "position", length = 50)
    private String position;

    @Column(length = 20)
    private String phone;

    /**
     * 邮箱
     */
    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "id_card", length = 18)
    private String idCard;

    @Column(name = "practice_no", length = 50)
    private String practiceNo;

    @Column(name = "employment_type", length = 20)
    private String employmentType;

    /**
     * 专科
     */
    @Column(name = "specialty", length = 100)
    private String specialty;

    /**
     * 简介
     */
    @Column(name = "introduction", columnDefinition = "TEXT")
    private String introduction;

    /**
     * 是否专家
     */
    @Column(name = "is_expert")
    private Boolean isExpert = false;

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

    /**
     * 获取员工姓名（返回staffName或name）
     */
    public String getName() {
        return staffName != null ? staffName : name;
    }

    /**
     * 设置员工姓名（同时设置staffName）
     */
    public void setName(String name) {
        this.name = name;
        this.staffName = name;
    }
}

