package com.health.usercenter.user.controller;

import com.health.common.dto.Result;
import com.health.usercenter.user.dto.CreatePermissionRequest;
import com.health.usercenter.user.dto.UpdatePermissionRequest;
import com.health.usercenter.user.entity.Permission;
import com.health.usercenter.user.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/permissions")
@RequiredArgsConstructor
@Tag(name = "权限管理接口", description = "权限管理相关接口")
public class PermissionController {

    private final PermissionService permissionService;

    /**
     * 获取所有权限
     */
    @GetMapping
    @Operation(summary = "获取所有权限", description = "获取系统中所有权限列表")
    public Result<List<Permission>> getAllPermissions() {
        List<Permission> permissions = permissionService.getAllPermissions();
        return Result.success(permissions);
    }

    /**
     * 根据ID获取权限
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取权限详情", description = "根据权限ID获取权限详细信息")
    public Result<Permission> getPermissionById(
            @Parameter(description = "权限ID") @PathVariable Long id) {
        Permission permission = permissionService.getPermissionById(id);
        return Result.success(permission);
    }

    /**
     * 根据编码获取权限
     */
    @GetMapping("/code/{code}")
    @Operation(summary = "根据编码获取权限", description = "根据权限编码获取权限信息")
    public Result<Permission> getPermissionByCode(
            @Parameter(description = "权限编码") @PathVariable String code) {
        Permission permission = permissionService.getPermissionByCode(code);
        return Result.success(permission);
    }

    /**
     * 根据资源类型获取权限列表
     */
    @GetMapping("/resource/{type}")
    @Operation(summary = "根据资源类型获取权限", description = "根据资源类型（menu, button, api）获取权限列表")
    public Result<List<Permission>> getPermissionsByResourceType(
            @Parameter(description = "资源类型") @PathVariable String type) {
        List<Permission> permissions = permissionService.getPermissionsByResourceType(type);
        return Result.success(permissions);
    }

    /**
     * 创建权限
     */
    @PostMapping
    @Operation(summary = "创建权限", description = "创建新的权限")
    public Result<Permission> createPermission(@Valid @RequestBody CreatePermissionRequest request) {
        Permission permission = permissionService.createPermission(request);
        return Result.success("权限创建成功", permission);
    }

    /**
     * 更新权限
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新权限", description = "更新指定的权限信息")
    public Result<Permission> updatePermission(
            @Parameter(description = "权限ID") @PathVariable Long id,
            @Valid @RequestBody UpdatePermissionRequest request) {
        Permission permission = permissionService.updatePermission(id, request);
        return Result.success("权限更新成功", permission);
    }

    /**
     * 删除权限
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除权限", description = "删除指定的权限")
    public Result<Void> deletePermission(@Parameter(description = "权限ID") @PathVariable Long id) {
        permissionService.deletePermission(id);
        return Result.success("权限删除成功", null);
    }
}

