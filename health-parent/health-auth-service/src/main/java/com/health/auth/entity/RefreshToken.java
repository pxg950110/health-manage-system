package com.health.auth.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 刷新令牌实体类
 */
@Data
@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 令牌字符串
     */
    @Column(nullable = false)
    private String token;

    /**
     * 过期时间
     */
    private LocalDateTime expiresAt;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 是否已撤销
     */
    @Column(name = "is_revoked")
    private Boolean isRevoked;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
