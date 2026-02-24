package com.health.auth.repository;

import com.health.auth.entity.EmailVerificationCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Email Verification Code Repository - Spring Data JPA
 */
public interface EmailVerificationCodeRepository extends JpaRepository<EmailVerificationCode, Long> {

    /**
     * 根据邮箱和验证类型查找有效的验证码
     */
    Optional<EmailVerificationCode> findByEmailAndVerificationTypeAndIsUsedFalseOrderByCreatedAtDesc(String email, String verificationType);

    /**
     * 删除过期的验证码
     */
    void deleteByExpiresAtBefore(java.time.LocalDateTime now);

    /**
     * 查找指定邮箱的最近验证码记录
     */
    List<EmailVerificationCode> findByEmailOrderByCreatedAtDesc(String email);
}
