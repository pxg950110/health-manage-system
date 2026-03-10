package com.health.usercenter.user.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;

/**
 * 权限实体
 */
@Data
@Entity
@Table(name = "sys_permission")
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 权限名称
     */
    @Column(nullable = false, length = 50)
    private String name;

    /**
     * 权限编码（唯一标识，如 user:read, user:write）
     */
    @Column(unique = true, nullable = false, length = 100)
    private String code;

    /**
     * 资源类型（menu, button, api）
     */
    @Column(name = "resource_type", nullable = false, length = 20)
    private String resourceType;

    /**
     * 资源路径（如 /api/user/**）
     */
    @Column(name = "resource_path")
    private String resourcePath;

    /**
     * 权限描述
     */
    private String description;

    /**
     * 父权限ID
     */
    @Column(name = "parent_id")
    private Long parentId;

    /**
     * 排序号
     */
    @Column(name = "sort_order")
    private Integer sortOrder;

    /**
     * 创建时间
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

