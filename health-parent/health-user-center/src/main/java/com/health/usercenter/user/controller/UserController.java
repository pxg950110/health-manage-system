package com.health.usercenter.user.controller;

import com.health.usercenter.user.dto.UpdatePreferencesRequest;
import com.health.usercenter.user.dto.UpdateProfileRequest;
import com.health.usercenter.user.dto.UserProfileDTO;
import com.health.usercenter.user.service.UserService;
import com.health.common.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Tag(name = "用户接口", description = "用户资料管理、偏好设置等接口")
public class UserController {

    private final UserService userService;

    /**
     * 获取当前用户资料
     */
    @GetMapping("/profile")
    @Operation(summary = "获取当前用户资料", description = "获取当前登录用户的详细信息")
    public Result<UserProfileDTO> getCurrentUserProfile() {
        UserProfileDTO profile = userService.getCurrentUserProfile();
        return Result.success(profile);
    }

    /**
     * 获取指定用户资料
     */
    @GetMapping("/profile/{userId}")
    @Operation(summary = "获取指定用户资料", description = "根据用户ID获取用户详细信息")
    public Result<UserProfileDTO> getUserProfile(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        UserProfileDTO profile = userService.getUserProfile(userId);
        return Result.success(profile);
    }

    /**
     * 更新当前用户资料
     */
    @PutMapping("/profile")
    @Operation(summary = "更新当前用户资料", description = "更新当前登录用户的资料信息")
    public Result<UserProfileDTO> updateCurrentUserProfile(@Valid @RequestBody UpdateProfileRequest request) {
        UserProfileDTO profile = userService.updateCurrentUserProfile(request);
        return Result.success("资料更新成功", profile);
    }

    /**
     * 更新用户偏好设置
     */
    @PutMapping("/preferences")
    @Operation(summary = "更新用户偏好设置", description = "更新当前登录用户的偏好设置")
    public Result<Void> updateCurrentUserPreferences(@Valid @RequestBody UpdatePreferencesRequest request) {
        userService.updateCurrentUserPreferences(request);
        return Result.success("偏好设置更新成功", null);
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查服务运行状态")
    public Result<String> health() {
        return Result.success("User Service is running", "OK");
    }
}

