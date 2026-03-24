package com.health.auth.service;

import com.health.auth.dto.*;
import com.health.auth.entity.PasswordResetToken;
import com.health.auth.entity.RefreshToken;
import com.health.auth.entity.User;
import com.health.auth.repository.PasswordResetTokenRepository;
import com.health.auth.repository.RefreshTokenRepository;
import com.health.auth.repository.UserRepository;
import com.health.common.exception.BusinessException;
import com.health.common.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 认证服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService implements IAuthService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;

    private static final String REFRESH_TOKEN_CACHE_KEY = "auth:refresh:";
    private static final int REFRESH_TOKEN_EXPIRE_DAYS = 7;

    /**
     * 用户注册
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("用户名已存在");
        }

        // 检查邮箱是否已存在
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("邮箱已被注册");
        }

        // 创建用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setHashedPassword(passwordEncoder.encode(request.getPassword()));
        user.setIsActive(true);
        user.setPreferences("{}");

        User savedUser = userRepository.save(user);
        log.info("用户注册成功: userId={}, username={}", savedUser.getId(), savedUser.getUsername());

        // 生成Token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", savedUser.getId());
        claims.put("username", savedUser.getUsername());
        claims.put("email", savedUser.getEmail());

        String accessToken = jwtUtil.generateToken(claims);
        String refreshToken = jwtUtil.generateRefreshToken(claims);

        // 保存刷新令牌
        saveRefreshToken(savedUser.getId(), refreshToken);

        return AuthResponse.builder()
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    /**
     * 检查用户名是否存在
     */
    public boolean checkUsernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * 用户登录
     */
    public AuthResponse login(LoginRequest request) {
        // 查找用户
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());
        if (userOpt.isEmpty()) {
            throw new BusinessException("用户名或密码错误");
        }

        User user = userOpt.get();

        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getHashedPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 检查账户是否被禁用
        if (!user.getIsActive()) {
            throw new BusinessException("账户已被禁用，请联系管理员");
        }

        log.info("用户登录成功: userId={}, username={}", user.getId(), user.getUsername());

        // 生成Token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("username", user.getUsername());
        claims.put("email", user.getEmail());

        String accessToken = jwtUtil.generateToken(claims);
        String refreshToken = jwtUtil.generateRefreshToken(claims);

        // 保存刷新令牌
        saveRefreshToken(user.getId(), refreshToken);

        return AuthResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    /**
     * 验证Token
     */
    public boolean validateToken(String token) {
        if (!jwtUtil.validateToken(token)) {
            return false;
        }

        // 检查是否是刷新令牌
        if (jwtUtil.isRefreshToken(token)) {
            return false;
        }

        return true;
    }

    /**
     * 刷新Token
     */
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        // 验证Token
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new BusinessException("刷新令牌无效");
        }

        if (!jwtUtil.isRefreshToken(refreshToken)) {
            throw new BusinessException("无效的刷新令牌");
        }

        // 查找刷新令牌记录
        Optional<RefreshToken> tokenOpt = refreshTokenRepository.findByToken(refreshToken);
        if (tokenOpt.isEmpty()) {
            throw new BusinessException("刷新令牌不存在");
        }

        RefreshToken tokenEntity = tokenOpt.get();

        // 检查是否已撤销
        if (tokenEntity.getIsRevoked()) {
            throw new BusinessException("刷新令牌已被撤销");
        }

        // 检查是否过期
        if (tokenEntity.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException("刷新令牌已过期");
        }

        // 撤销旧令牌
        tokenEntity.setIsRevoked(true);
        refreshTokenRepository.save(tokenEntity);

        // 查找用户
        Optional<User> userOpt = userRepository.findById(tokenEntity.getUserId());
        if (userOpt.isEmpty()) {
            throw new BusinessException("用户不存在");
        }

        User user = userOpt.get();

        // 生成新Token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("username", user.getUsername());
        claims.put("email", user.getEmail());

        String newAccessToken = jwtUtil.generateToken(claims);
        String newRefreshToken = jwtUtil.generateRefreshToken(claims);

        // 保存新刷新令牌
        saveRefreshToken(user.getId(), newRefreshToken);

        return AuthResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }

    /**
     * 修改密码
     */
    @Transactional
    public void changePassword(ChangePasswordRequest request, Long userId) {
        // 检查新密码和确认密码是否一致
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("新密码和确认密码不一致");
        }

        // 查找用户
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new BusinessException("用户不存在");
        }

        User user = userOpt.get();

        // 验证旧密码
        if (!passwordEncoder.matches(request.getOldPassword(), user.getHashedPassword())) {
            throw new BusinessException("旧密码错误");
        }

        // 检查新密码是否与旧密码相同
        if (passwordEncoder.matches(request.getNewPassword(), user.getHashedPassword())) {
            throw new BusinessException("新密码不能与旧密码相同");
        }

        // 更新密码
        user.setHashedPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        log.info("用户修改密码成功: userId={}", userId);
    }

    /**
     * 保存刷新令牌
     */
    private void saveRefreshToken(Long userId, String token) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(userId);
        refreshToken.setToken(token);
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(REFRESH_TOKEN_EXPIRE_DAYS));
        refreshToken.setIsRevoked(false);
        refreshTokenRepository.save(refreshToken);
    }

    /**
     * 用户登出
     */
    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken == null) {
            return;
        }

        // 查找刷新令牌
        Optional<RefreshToken> tokenOpt = refreshTokenRepository.findByToken(refreshToken);
        if (tokenOpt.isPresent()) {
            RefreshToken tokenEntity = tokenOpt.get();
            // 撤销令牌
            tokenEntity.setIsRevoked(true);
            refreshTokenRepository.save(tokenEntity);

            log.info("用户登出成功: userId={}", tokenEntity.getUserId());
        }
    }

    /**
     * 发送忘记密码邮件
     */
    @Transactional
    public void sendForgotPasswordEmail(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            // 为了安全，不暴露用户是否存在
            log.info("忘记密码请求，邮箱未注册: email={}", email);
            return;
        }

        User user = userOpt.get();

        // 删除之前的重置令牌
        passwordResetTokenRepository.deleteByUserId(user.getId());

        // 生成新的重置令牌
        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUserId(user.getId());
        resetToken.setToken(token);
        resetToken.setExpiresAt(LocalDateTime.now().plusHours(24));
        resetToken.setIsUsed(false);
        passwordResetTokenRepository.save(resetToken);

        // TODO: 调用邮件服务发送重置链接
        // emailService.sendPasswordResetEmail(email, token);

        log.info("发送密码重置邮件: userId={}, email={}", user.getId(), email);
    }

    /**
     * 重置密码
     */
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("两次密码输入不一致");
        }

        Optional<PasswordResetToken> tokenOpt = passwordResetTokenRepository.findByToken(request.getToken());
        if (tokenOpt.isEmpty()) {
            throw new BusinessException("无效的重置令牌");
        }

        PasswordResetToken resetToken = tokenOpt.get();

        if (Boolean.TRUE.equals(resetToken.getIsUsed())) {
            throw new BusinessException("重置令牌已使用");
        }

        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException("重置令牌已过期");
        }

        Optional<User> userOpt = userRepository.findById(resetToken.getUserId());
        if (userOpt.isEmpty()) {
            throw new BusinessException("用户不存在");
        }

        User user = userOpt.get();
        user.setHashedPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // 标记令牌已使用
        resetToken.setIsUsed(true);
        resetToken.setUsedAt(LocalDateTime.now());
        passwordResetTokenRepository.save(resetToken);

        log.info("用户重置密码成功: userId={}", user.getId());
    }
}
