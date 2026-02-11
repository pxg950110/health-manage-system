package com.health.auth.service;

import com.health.auth.dto.*;
import com.health.auth.entity.RefreshToken;
import com.health.auth.entity.User;
import com.health.auth.repository.RefreshTokenMapper;
import com.health.auth.repository.UserMapper;
import com.health.common.exception.BusinessException;
import com.health.common.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 认证服务单元测试
 * 测试用户注册、登录、Token刷新、密码修改等核心功能
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("认证服务测试")
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private RefreshTokenMapper refreshTokenMapper;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setHashedPassword(passwordEncoder.encode("password123"));
        testUser.setIsActive(true);
        testUser.setPreferences("{}");
    }

    @Test
    @DisplayName("用户注册 - 成功")
    void register_Success() {
        // Given
        RegisterRequest request = new RegisterRequest();
        request.setUsername("newuser");
        request.setEmail("newuser@example.com");
        request.setPassword("password123");

        when(userMapper.exists(any())).thenReturn(false);
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(2L);
            return 1;
        });
        when(jwtUtil.generateToken(anyLong(), anyString())).thenReturn("access-token");
        when(jwtUtil.generateRefreshToken(anyLong(), anyString())).thenReturn("refresh-token");

        // When
        AuthResponse response = authService.register(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo("access-token");
        assertThat(response.getRefreshToken()).isEqualTo("refresh-token");
        assertThat(response.getUserId()).isEqualTo(2L);
        verify(userMapper, times(1)).insert(any(User.class));
        verify(refreshTokenMapper, times(1)).insert(any(RefreshToken.class));
    }

    @Test
    @DisplayName("用户注册 - 用户名已存在")
    void register_UsernameExists() {
        // Given
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser");
        request.setEmail("newuser@example.com");
        request.setPassword("password123");

        when(userMapper.exists(any())).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户名已存在");
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    @DisplayName("用户注册 - 邮箱已存在")
    void register_EmailExists() {
        // Given
        RegisterRequest request = new RegisterRequest();
        request.setUsername("newuser");
        request.setEmail("test@example.com");
        request.setPassword("password123");

        when(userMapper.exists(any())).thenReturn(false).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("邮箱已被注册");
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    @DisplayName("用户登录 - 成功")
    void login_Success() {
        // Given
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("password123");

        when(userMapper.selectOne(any())).thenReturn(testUser);
        when(jwtUtil.generateToken(anyLong(), anyString())).thenReturn("access-token");
        when(jwtUtil.generateRefreshToken(anyLong(), anyString())).thenReturn("refresh-token");

        // When
        AuthResponse response = authService.login(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getUsername()).isEqualTo("testuser");
        assertThat(response.getEmail()).isEqualTo("test@example.com");
        verify(refreshTokenMapper, times(1)).insert(any(RefreshToken.class));
    }

    @Test
    @DisplayName("用户登录 - 用户名不存在")
    void login_UserNotFound() {
        // Given
        LoginRequest request = new LoginRequest();
        request.setUsername("nonexistent");
        request.setPassword("password123");

        when(userMapper.selectOne(any())).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户名或密码错误");
    }

    @Test
    @DisplayName("用户登录 - 密码错误")
    void login_WrongPassword() {
        // Given
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("wrongpassword");

        when(userMapper.selectOne(any())).thenReturn(testUser);

        // When & Then
        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户名或密码错误");
    }

    @Test
    @DisplayName("用户登录 - 账户被禁用")
    void login_AccountDisabled() {
        // Given
        testUser.setIsActive(false);
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("password123");

        when(userMapper.selectOne(any())).thenReturn(testUser);

        // When & Then
        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("账户已被禁用，请联系管理员");
    }

    @Test
    @DisplayName("验证Token - 有效Token")
    void validateToken_Valid() {
        // Given
        String token = "valid-token";
        when(jwtUtil.validateToken(token)).thenReturn(true);
        when(jwtUtil.isRefreshToken(token)).thenReturn(false);

        // When
        boolean result = authService.validateToken(token);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("验证Token - 无效Token")
    void validateToken_Invalid() {
        // Given
        String token = "invalid-token";
        when(jwtUtil.validateToken(token)).thenReturn(false);

        // When
        boolean result = authService.validateToken(token);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("验证Token - 刷新Token")
    void validateToken_RefreshToken() {
        // Given
        String token = "refresh-token";
        when(jwtUtil.validateToken(token)).thenReturn(true);
        when(jwtUtil.isRefreshToken(token)).thenReturn(true);

        // When
        boolean result = authService.validateToken(token);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("修改密码 - 成功")
    void changePassword_Success() {
        // Given
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setOldPassword("password123");
        request.setNewPassword("newpassword123");
        request.setConfirmPassword("newpassword123");

        when(userMapper.selectById(1L)).thenReturn(testUser);

        // When
        assertThatCode(() -> authService.changePassword(request, 1L))
                .doesNotThrowAnyException();

        // Then
        verify(userMapper, times(1)).updateById(any(User.class));
    }

    @Test
    @DisplayName("修改密码 - 新密码与确认密码不一致")
    void changePassword_PasswordMismatch() {
        // Given
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setOldPassword("password123");
        request.setNewPassword("newpassword123");
        request.setConfirmPassword("different");

        // When & Then
        assertThatThrownBy(() -> authService.changePassword(request, 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("新密码和确认密码不一致");
    }

    @Test
    @DisplayName("修改密码 - 旧密码错误")
    void changePassword_WrongOldPassword() {
        // Given
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setOldPassword("wrongpassword");
        request.setNewPassword("newpassword123");
        request.setConfirmPassword("newpassword123");

        when(userMapper.selectById(1L)).thenReturn(testUser);

        // When & Then
        assertThatThrownBy(() -> authService.changePassword(request, 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("旧密码错误");
    }

    @Test
    @DisplayName("修改密码 - 新密码与旧密码相同")
    void changePassword_SameAsOldPassword() {
        // Given
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setOldPassword("password123");
        request.setNewPassword("password123");
        request.setConfirmPassword("password123");

        when(userMapper.selectById(1L)).thenReturn(testUser);

        // When & Then
        assertThatThrownBy(() -> authService.changePassword(request, 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("新密码不能与旧密码相同");
    }

    @Test
    @DisplayName("刷新Token - 成功")
    void refreshToken_Success() {
        // Given
        String refreshToken = "valid-refresh-token";
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken(refreshToken);

        RefreshToken tokenEntity = new RefreshToken();
        tokenEntity.setId(1L);
        tokenEntity.setUserId(1L);
        tokenEntity.setToken(refreshToken);
        tokenEntity.setExpiresAt(LocalDateTime.now().plusDays(7));
        tokenEntity.setIsRevoked(false);

        when(jwtUtil.validateToken(refreshToken)).thenReturn(true);
        when(jwtUtil.isRefreshToken(refreshToken)).thenReturn(true);
        when(refreshTokenMapper.selectOne(any())).thenReturn(tokenEntity);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(jwtUtil.generateToken(anyLong(), anyString())).thenReturn("new-access-token");
        when(jwtUtil.generateRefreshToken(anyLong(), anyString())).thenReturn("new-refresh-token");

        // When
        AuthResponse response = authService.refreshToken(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo("new-access-token");
        assertThat(response.getRefreshToken()).isEqualTo("new-refresh-token");
    }

    @Test
    @DisplayName("刷新Token - Token已撤销")
    void refreshToken_Revoked() {
        // Given
        String refreshToken = "revoked-token";
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken(refreshToken);

        RefreshToken tokenEntity = new RefreshToken();
        tokenEntity.setId(1L);
        tokenEntity.setUserId(1L);
        tokenEntity.setToken(refreshToken);
        tokenEntity.setExpiresAt(LocalDateTime.now().plusDays(7));
        tokenEntity.setIsRevoked(true);

        when(jwtUtil.validateToken(refreshToken)).thenReturn(true);
        when(jwtUtil.isRefreshToken(refreshToken)).thenReturn(true);
        when(refreshTokenMapper.selectOne(any())).thenReturn(tokenEntity);

        // When & Then
        assertThatThrownBy(() -> authService.refreshToken(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("刷新令牌已被撤销");
    }

    @Test
    @DisplayName("刷新Token - Token已过期")
    void refreshToken_Expired() {
        // Given
        String refreshToken = "expired-token";
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken(refreshToken);

        RefreshToken tokenEntity = new RefreshToken();
        tokenEntity.setId(1L);
        tokenEntity.setUserId(1L);
        tokenEntity.setToken(refreshToken);
        tokenEntity.setExpiresAt(LocalDateTime.now().minusDays(1));
        tokenEntity.setIsRevoked(false);

        when(jwtUtil.validateToken(refreshToken)).thenReturn(true);
        when(jwtUtil.isRefreshToken(refreshToken)).thenReturn(true);
        when(refreshTokenMapper.selectOne(any())).thenReturn(tokenEntity);

        // When & Then
        assertThatThrownBy(() -> authService.refreshToken(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("刷新令牌已过期");
    }
}
