package com.health.auth.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 邮箱验证码实体
 */
@Data
@Entity
@Table(name = "sys_email_verification_code")
public class EmailVerificationCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 用户ID
     */
    @Column(name = "user_id")
    private Long userId;

    /**
     * 邮箱地址
     */
    @Column(name = "email")
    private String email;

    /**
     * 验证码（6位数字）
     */
    @Column(name = "code")
    private String code;

    /**
     * 验证码过期时间（10分钟）
     */
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    /**
     * 是否已使用
     */
    @Column(name = "is_used")
    private Boolean isUsed;

    /**
     * 验证类型（register, reset_password）
     */
    @Column(name = "verification_type")
    private String verificationType;

    /**
     * 创建时间
     */
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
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
}
