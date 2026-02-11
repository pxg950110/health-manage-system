package com.health.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.health.user.dto.UpdatePreferencesRequest;
import com.health.user.dto.UpdateProfileRequest;
import com.health.user.dto.UserProfileDTO;
import com.health.user.entity.User;
import com.health.user.repository.UserMapper;
import com.health.common.context.UserContext;
import com.health.common.exception.BusinessException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 用户服务单元测试
 * 测试用户信息管理、资料更新等核心功能
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("用户服务测试")
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setIsActive(true);
        testUser.setAvatarUrl("https://example.com/avatar.jpg");
        testUser.setPreferences("{\"theme\":\"light\",\"language\":\"zh\"}");
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    @DisplayName("获取用户资料 - 成功")
    void getUserProfile_Success() {
        // Given
        Long userId = 1L;
        when(userMapper.selectById(userId)).thenReturn(testUser);

        // When
        UserProfileDTO profile = userService.getUserProfile(userId);

        // Then
        assertThat(profile).isNotNull();
        assertThat(profile.getUsername()).isEqualTo("testuser");
        assertThat(profile.getEmail()).isEqualTo("test@example.com");
        verify(userMapper, times(1)).selectById(userId);
    }

    @Test
    @DisplayName("获取用户资料 - 用户不存在")
    void getUserProfile_UserNotFound() {
        // Given
        Long userId = 999L;
        when(userMapper.selectById(userId)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> userService.getUserProfile(userId))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户不存在");
        verify(userMapper, times(1)).selectById(userId);
    }

    @Test
    @DisplayName("获取当前用户资料 - 成功")
    void getCurrentUserProfile_Success() {
        // Given
        UserContext.setUserId(1L);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        // When
        UserProfileDTO profile = userService.getCurrentUserProfile();

        // Then
        assertThat(profile).isNotNull();
        assertThat(profile.getUsername()).isEqualTo("testuser");
        verify(userMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("获取当前用户资料 - 未登录")
    void getCurrentUserProfile_NotLoggedIn() {
        // Given - UserContext.getUserId() will return null

        // When & Then
        assertThatThrownBy(() -> userService.getCurrentUserProfile())
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户未登录");
        verify(userMapper, never()).selectById(any());
    }

    @Test
    @DisplayName("更新用户资料 - 成功（邮箱变更）")
    void updateProfile_WithEmailChange() {
        // Given
        Long userId = 1L;
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setEmail("newemail@example.com");
        request.setPreferences("{\"theme\":\"dark\"}");

        when(userMapper.selectById(userId)).thenReturn(testUser);
        when(userMapper.exists(any(LambdaQueryWrapper.class))).thenReturn(false);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        // When
        UserProfileDTO result = userService.updateProfile(userId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(testUser.getEmail()).isEqualTo("newemail@example.com");
        verify(userMapper, times(1)).updateById(any(User.class));
    }

    @Test
    @DisplayName("更新用户资料 - 成功（仅偏好设置）")
    void updateProfile_OnlyPreferences() {
        // Given
        Long userId = 1L;
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setPreferences("{\"theme\":\"dark\"}");

        when(userMapper.selectById(userId)).thenReturn(testUser);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        // When
        UserProfileDTO result = userService.updateProfile(userId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(testUser.getPreferences()).isEqualTo("{\"theme\":\"dark\"}");
        verify(userMapper, times(1)).updateById(any(User.class));
        // exists() should not be called since email is not changing
        verify(userMapper, never()).exists(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("更新用户资料 - 邮箱已被其他用户使用")
    void updateProfile_EmailAlreadyExists() {
        // Given
        Long userId = 1L;
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setEmail("existing@example.com");

        when(userMapper.selectById(userId)).thenReturn(testUser);
        when(userMapper.exists(any(LambdaQueryWrapper.class))).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> userService.updateProfile(userId, request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("邮箱已被其他用户使用");
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    @DisplayName("更新当前用户资料 - 成功")
    void updateCurrentUserProfile_Success() {
        // Given
        UserContext.setUserId(1L);
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setEmail("newemail@example.com");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(userMapper.exists(any(LambdaQueryWrapper.class))).thenReturn(false);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        // When
        UserProfileDTO result = userService.updateCurrentUserProfile(request);

        // Then
        assertThat(result).isNotNull();
        verify(userMapper, times(1)).updateById(any(User.class));
    }

    @Test
    @DisplayName("更新当前用户资料 - 未登录")
    void updateCurrentUserProfile_NotLoggedIn() {
        // Given - UserContext.getUserId() will return null
        UpdateProfileRequest request = new UpdateProfileRequest();

        // When & Then
        assertThatThrownBy(() -> userService.updateCurrentUserProfile(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户未登录");
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    @DisplayName("更新用户偏好设置 - 成功")
    void updatePreferences_Success() {
        // Given
        Long userId = 1L;
        UpdatePreferencesRequest request = new UpdatePreferencesRequest();
        request.setPreferences("{\"theme\":\"dark\",\"notifications\":true}");

        when(userMapper.selectById(userId)).thenReturn(testUser);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        // When
        userService.updatePreferences(userId, request);

        // Then
        assertThat(testUser.getPreferences()).isEqualTo("{\"theme\":\"dark\",\"notifications\":true}");
        verify(userMapper, times(1)).updateById(any(User.class));
    }

    @Test
    @DisplayName("更新用户偏好设置 - 用户不存在")
    void updatePreferences_UserNotFound() {
        // Given
        Long userId = 999L;
        UpdatePreferencesRequest request = new UpdatePreferencesRequest();
        request.setPreferences("{\"theme\":\"dark\"}");

        when(userMapper.selectById(userId)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> userService.updatePreferences(userId, request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户不存在");
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    @DisplayName("更新当前用户偏好设置 - 成功")
    void updateCurrentUserPreferences_Success() {
        // Given
        UserContext.setUserId(1L);
        UpdatePreferencesRequest request = new UpdatePreferencesRequest();
        request.setPreferences("{\"theme\":\"dark\"}");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        // When
        userService.updateCurrentUserPreferences(request);

        // Then
        assertThat(testUser.getPreferences()).isEqualTo("{\"theme\":\"dark\"}");
        verify(userMapper, times(1)).updateById(any(User.class));
    }

    @Test
    @DisplayName("更新当前用户偏好设置 - 未登录")
    void updateCurrentUserPreferences_NotLoggedIn() {
        // Given - UserContext.getUserId() will return null
        UpdatePreferencesRequest request = new UpdatePreferencesRequest();

        // When & Then
        assertThatThrownBy(() -> userService.updateCurrentUserPreferences(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户未登录");
        verify(userMapper, never()).updateById(any(User.class));
    }
}
