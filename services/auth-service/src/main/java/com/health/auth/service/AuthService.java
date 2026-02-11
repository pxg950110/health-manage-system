package com.health.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.health.auth.dto.*;
import com.health.auth.entity.RefreshToken;
import com.health.auth.entity.User;
import com.health.auth.repository.RefreshTokenMapper;
import com.health.auth.repository.UserMapper;
import com.health.common.constants.Constants;
import com.health.common.exception.BusinessException;
import com.health.common.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 认证服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final RefreshTokenMapper refreshTokenMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 用户注册
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<User> usernameQuery = new LambdaQueryWrapper<>();
        usernameQuery.eq(User::getUsername, request.getUsername());
        if (userMapper.exists(usernameQuery)) {
            throw new BusinessException("用户名已存在");
        }

        // 检查邮箱是否已存在
        LambdaQueryWrapper<User> emailQuery = new LambdaQueryWrapper<>();
        emailQuery.eq(User::getEmail, request.getEmail());
        if (userMapper.exists(emailQuery)) {
            throw new BusinessException("邮箱已被注册");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setHashedPassword(passwordEncoder.encode(request.getPassword()));
        user.setIsActive(true);
        user.setPreferences("{}");

        userMapper.insert(user);

        log.info("用户注册成功: userId={}, username={}", user.getId(), user.getUsername());

        // 生成Token
        return generateAuthResponse(user);
    }

    /**
     * 用户登录
     */
    public AuthResponse login(LoginRequest request) {
        // 查找用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, request.getUsername());
        User user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getHashedPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 检查账户状态
        if (!user.getIsActive()) {
            throw new BusinessException("账户已被禁用，请联系管理员");
        }

        log.info("用户登录成功: userId={}, username={}", user.getId(), user.getUsername());

        // 生成Token
        return generateAuthResponse(user);
    }

    /**
     * 刷新Token
     */
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        // 验证Refresh Token
        if (!jwtUtil.validateToken(refreshToken) || !jwtUtil.isRefreshToken(refreshToken)) {
            throw new BusinessException("无效的刷新令牌");
        }

        // 从数据库查找Refresh Token
        LambdaQueryWrapper<RefreshToken> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RefreshToken::getToken, refreshToken);
        RefreshToken tokenEntity = refreshTokenMapper.selectOne(queryWrapper);

        if (tokenEntity == null) {
            throw new BusinessException("刷新令牌不存在");
        }

        if (tokenEntity.getIsRevoked()) {
            throw new BusinessException("刷新令牌已被撤销");
        }

        if (tokenEntity.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException("刷新令牌已过期");
        }

        // 查找用户
        User user = userMapper.selectById(tokenEntity.getUserId());
        if (user == null || !user.getIsActive()) {
            throw new BusinessException("用户不存在或已被禁用");
        }

        // 撤销旧的Refresh Token
        tokenEntity.setIsRevoked(true);
        refreshTokenMapper.updateById(tokenEntity);

        log.info("刷新Token成功: userId={}, username={}", user.getId(), user.getUsername());

        // 生成新的Token
        return generateAuthResponse(user);
    }

    /**
     * 验证Token
     */
    public boolean validateToken(String token) {
        return jwtUtil.validateToken(token) && !jwtUtil.isRefreshToken(token);
    }

    /**
     * 生成认证响应
     */
    @Transactional
    protected AuthResponse generateAuthResponse(User user) {
        // 生成Access Token和Refresh Token
        String accessToken = jwtUtil.generateToken(user.getId(), user.getUsername());
        String refreshTokenStr = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());

        // 保存Refresh Token到数据库
        RefreshToken refreshTokenEntity = new RefreshToken();
        refreshTokenEntity.setUserId(user.getId());
        refreshTokenEntity.setToken(refreshTokenStr);
        refreshTokenEntity.setExpiresAt(LocalDateTime.now().plusDays(7)); // 7天有效期
        refreshTokenEntity.setIsRevoked(false);
        refreshTokenMapper.insert(refreshTokenEntity);

        // 构建响应
        AuthResponse response = new AuthResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshTokenStr);
        response.setTokenType("Bearer");
        response.setExpiresIn(86400L); // 24小时
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());

        return response;
    }

    /**
     * 登出（撤销Refresh Token）
     */
    @Transactional
    public void logout(String refreshToken) {
        LambdaQueryWrapper<RefreshToken> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RefreshToken::getToken, refreshToken);
        RefreshToken tokenEntity = refreshTokenMapper.selectOne(queryWrapper);

        if (tokenEntity != null) {
            tokenEntity.setIsRevoked(true);
            refreshTokenMapper.updateById(tokenEntity);
            log.info("用户登出成功: userId={}", tokenEntity.getUserId());
        }
    }

    /**
     * 修改密码
     */
    @Transactional
    public void changePassword(ChangePasswordRequest request, Long userId) {
        // 验证新密码和确认密码是否一致
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("新密码和确认密码不一致");
        }

        // 查找用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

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
        userMapper.updateById(user);

        log.info("用户修改密码成功: userId={}", userId);

        // 撤销所有该用户的Refresh Token，强制重新登录
        LambdaQueryWrapper<RefreshToken> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RefreshToken::getUserId, userId);
        queryWrapper.eq(RefreshToken::getIsRevoked, false);
        refreshTokenMapper.selectList(queryWrapper).forEach(token -> {
            token.setIsRevoked(true);
            refreshTokenMapper.updateById(token);
        });
    }
}
