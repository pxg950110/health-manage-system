package com.health.auth.repository;

import com.health.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Refresh Token Repository - Spring Data JPA
 */
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /**
     * 根据用户ID查找有效的刷新令牌
     */
    List<RefreshToken> findByUserIdAndIsRevokedFalse(Long userId);

    /**
     * 根据令牌字符串查找刷新令牌
     */
    Optional<RefreshToken> findByToken(String token);

    /**
     * 删除用户的所有刷新令牌
     */
    void deleteByUserId(Long userId);
}
