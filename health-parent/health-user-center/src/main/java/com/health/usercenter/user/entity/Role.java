package com.health.usercenter.user.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;

/**
 * 角色实体
 */
@Data
@Entity
@Table(name = "sys_role")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 角色名称
     */
    @Column(nullable = false, length = 50)
    private String name;

    /**
     * 角色编码（唯一标识）
     */
    @Column(unique = true, nullable = false, length = 50)
    private String code;

    /**
     * 角色描述
     */
    @Column(length = 200)
    private String description;

    /**
     * 是否启用
     */
    @Column(name = "is_enabled")
    private Integer isEnabled;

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

