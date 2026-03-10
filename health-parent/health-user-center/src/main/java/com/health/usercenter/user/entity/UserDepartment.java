package com.health.usercenter.user.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;

/**
 * 科室实体
 */
@Data
@Entity
@Table(name = "sys_department")
public class UserDepartment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 科室名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 科室编码（唯一标识）
     */
    @Column(unique = true, nullable = false, length = 50)
    private String code;

    /**
     * 父科室ID
     */
    @Column(name = "parent_id")
    private Long parentId;

    /**
     * 科室类型：clinical(临床), medical_tech(医技), administrative(行政), support(后勤)
     */
    @Column(length = 30)
    private String type;

    /**
     * 科室描述
     */
    @Column(length = 500)
    private String description;

    /**
     * 排序
     */
    @Column(name = "sort_order")
    private Integer sortOrder;

    /**
     * 状态：1-启用，0-禁用
     */
    @Column(name = "is_enabled")
    private Integer isEnabled;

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
