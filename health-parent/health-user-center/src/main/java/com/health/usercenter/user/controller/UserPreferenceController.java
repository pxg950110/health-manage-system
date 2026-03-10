package com.health.usercenter.user.controller;

import com.health.common.context.UserContext;
import com.health.common.dto.Result;
import com.health.common.exception.BusinessException;
import com.health.usercenter.user.dto.ThemeDTO;
import com.health.usercenter.user.dto.UserPreferenceDTO;
import com.health.usercenter.user.service.UserPreferenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 用户偏好设置控制器
 */
@Slf4j
@RestController
@RequestMapping("/user/preferences")
@RequiredArgsConstructor
@Tag(name = "用户偏好设置接口", description = "用户主题、通知、隐私等偏好设置接口")
public class UserPreferenceController {

    private final UserPreferenceService userPreferenceService;

    private Long getCurrentUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }
        return userId;
    }

    /**
     * 获取用户所有偏好设置
     */
    @GetMapping
    @Operation(summary = "获取用户偏好", description = "获取用户的所有偏好设置（主题、通知、隐私等）")
    public Result<List<UserPreferenceDTO>> getUserPreferences() {
        Long userId = getCurrentUserId();
        List<UserPreferenceDTO> preferences = userPreferenceService.getUserPreferences(userId);
        return Result.success("获取偏好成功", preferences);
    }

    /**
     * 更新用户偏好
     */
    @PostMapping
    @Operation(summary = "更新用户偏好", description = "更新用户偏好设置")
    public Result<UserPreferenceDTO> updateUserPreferences(@Valid @RequestBody UserPreferenceDTO request) {
        Long userId = getCurrentUserId();
        UserPreferenceDTO preferences = userPreferenceService.saveUserPreference(
                userId, request.getPreferenceType(), request.getPreferenceData());
        return Result.success("更新偏好成功", preferences);
    }

    /**
     * 重置为默认设置
     */
    @PostMapping("/reset/{preferenceType}")
    @Operation(summary = "重置偏好", description = "将指定类型的偏好重置为默认值")
    public Result<Void> resetToDefaults(
            @Parameter(description = "偏好类型（theme, notification, privacy, system）") @PathVariable String preferenceType) {

        Long userId = getCurrentUserId();
        userPreferenceService.deleteUserPreference(userId, preferenceType);
        return Result.success("重置成功", null);
    }

    /**
     * 获取主题设置
     */
    @GetMapping("/theme")
    @Operation(summary = "获取主题设置", description = "获取用户的主题偏好设置")
    public Result<ThemeDTO> getThemeSettings() {
        Long userId = getCurrentUserId();
        ThemeDTO theme = userPreferenceService.getThemePreference(userId);
        return Result.success("获取主题成功", theme);
    }

    /**
     * 更新主题设置
     */
    @PostMapping("/theme")
    @Operation(summary = "更新主题设置", description = "更新用户的主题偏好设置")
    public Result<UserPreferenceDTO> updateThemeSettings(@Valid @RequestBody ThemeDTO request) {
        Long userId = getCurrentUserId();
        UserPreferenceDTO preferences = userPreferenceService.saveUserPreference(
                userId, "theme", request.getMode());
        return Result.success("更新主题成功", preferences);
    }

    /**
     * 获取通知设置
     */
    @GetMapping("/notification")
    @Operation(summary = "获取通知设置", description = "获取用户的通知偏好设置")
    public Result<UserPreferenceDTO> getNotificationSettings() {
        Long userId = getCurrentUserId();
        UserPreferenceDTO preferences = userPreferenceService.getUserPreference(userId, "notification");
        return Result.success("获取通知设置成功", preferences);
    }

    /**
     * 更新通知设置
     */
    @PostMapping("/notification")
    @Operation(summary = "更新通知设置", description = "更新用户的通知偏好设置")
    public Result<UserPreferenceDTO> updateNotificationSettings(@RequestBody Map<String, Object> request) {
        Long userId = getCurrentUserId();
        UserPreferenceDTO preferences = userPreferenceService.saveUserPreference(
                userId, "notification", request.toString());
        return Result.success("更新通知设置成功", preferences);
    }

    /**
     * 获取隐私设置
     */
    @GetMapping("/privacy")
    @Operation(summary = "获取隐私设置", description = "获取用户的隐私偏好设置")
    public Result<UserPreferenceDTO> getPrivacySettings() {
        Long userId = getCurrentUserId();
        UserPreferenceDTO preferences = userPreferenceService.getUserPreference(userId, "privacy");
        return Result.success("获取隐私设置成功", preferences);
    }

    /**
     * 更新隐私设置
     */
    @PostMapping("/privacy")
    @Operation(summary = "更新隐私设置", description = "更新用户的隐私偏好设置")
    public Result<UserPreferenceDTO> updatePrivacySettings(@RequestBody Map<String, Object> request) {
        Long userId = getCurrentUserId();
        UserPreferenceDTO preferences = userPreferenceService.saveUserPreference(
                userId, "privacy", request.toString());
        return Result.success("更新隐私设置成功", preferences);
    }

    /**
     * 获取系统设置
     */
    @GetMapping("/system")
    @Operation(summary = "获取系统设置", description = "获取用户的系统偏好设置")
    public Result<UserPreferenceDTO> getSystemSettings() {
        Long userId = getCurrentUserId();
        UserPreferenceDTO preferences = userPreferenceService.getUserPreference(userId, "system");
        return Result.success("获取系统设置成功", preferences);
    }

    /**
     * 更新系统设置
     */
    @PostMapping("/system")
    @Operation(summary = "更新系统设置", description = "更新用户的系统偏好设置")
    public Result<UserPreferenceDTO> updateSystemSettings(@RequestBody Map<String, Object> request) {
        Long userId = getCurrentUserId();
        UserPreferenceDTO preferences = userPreferenceService.saveUserPreference(
                userId, "system", request.toString());
        return Result.success("更新系统设置成功", preferences);
    }
}

