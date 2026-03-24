package com.health.auth.service;

import com.health.auth.dto.*;

/**
 * 认证服务接口
 */
public interface IAuthService {

    /**
     * 用户注册
     */
    AuthResponse register(RegisterRequest request);

    /**
     * 检查用户名是否存在
     */
    boolean checkUsernameExists(String username);

    /**
     * 用户登录
     */
    AuthResponse login(LoginRequest request);

    /**
     * 验证Token
     */
    boolean validateToken(String token);

    /**
     * 刷新Token
     */
    AuthResponse refreshToken(RefreshTokenRequest request);

    /**
     * 修改密码
     */
    void changePassword(ChangePasswordRequest request, Long userId);

    /**
     * 用户登出
     */
    void logout(String refreshToken);

    /**
     * 发送忘记密码邮件
     */
    void sendForgotPasswordEmail(String email);

    /**
     * 重置密码
     */
    void resetPassword(ResetPasswordRequest request);
}
