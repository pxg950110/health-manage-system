package com.health.usercenter.user.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;

/**
 * 员工字典实体
 */
@Data
@Entity
@Table(name = "sys_staff")
public class Staff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 工号
     */
    @Column(name = "employee_no", unique = true, nullable = false, length = 50)
    private String employeeNo;

    /**
     * 姓名
     */
    @Column(nullable = false, length = 50)
    private String name;

    /**
     * 所属科室ID
     */
    @Column(name = "department_id")
    private Long departmentId;

    /**
     * 职位
     */
    @Column(length = 50)
    private String position;

    /**
     * 职称
     */
    @Column(length = 50)
    private String title;

    /**
     * 联系电话
     */
    @Column(length = 20)
    private String phone;

    /**
     * 邮箱
     */
    @Column(length = 100)
    private String email;

    /**
     * 性别：M-男，F-女
     */
    @Column(length = 1)
    private String gender;

    /**
     * 状态：1-在职，0-离职
     */
    @Column(name = "is_active")
    private Integer isActive;

    /**
     * 是否系统内置
     */
    @Column(name = "is_system")
    private Integer isSystem;

    /**
     * 创建时间
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

