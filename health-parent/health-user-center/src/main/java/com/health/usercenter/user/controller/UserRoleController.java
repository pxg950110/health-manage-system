package com.health.usercenter.user.controller;

import com.health.common.dto.Result;
import com.health.usercenter.user.dto.UserPermissionsDTO;
import com.health.usercenter.user.dto.AssignRolesRequest;
import com.health.usercenter.user.dto.CreateRoleRequest;
import com.health.usercenter.user.dto.UpdateRoleRequest;
import com.health.usercenter.user.dto.RoleDTO;
import com.health.usercenter.user.entity.UserRole;
import com.health.usercenter.user.service.RoleService;
import com.health.usercenter.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户角色管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/user-roles")
@RequiredArgsConstructor
@Tag(name = "用户角色管理", description = "管理用户与角色的关联关系")
public class UserRoleController {

    private final UserService userService;
    private final RoleService roleService;

    /**
     * 获取用户的所有角色列表
     */
    @GetMapping
    @Operation(summary = "获取用户的所有角色", description = "获取当前登录用户的所有角色列表")
    public Result<List<RoleDTO>> getUserRoles() {
        List<RoleDTO> roles = roleService.getAllRoles();
        return Result.success(roles);
    }

    /**
     * 为用户分配角色
     */
    @PostMapping("/assign")
    @Operation(summary = "为用户分配角色", description = "为指定用户分配一个或多个角色")
    public Result<Void> assignRoles(@Valid @RequestBody AssignRolesRequest request) {
        userService.assignRolesToUsers(request);
        return Result.success("角色分配成功", null);
    }

    /**
     * 获取用户的角色列表
     */
    @GetMapping("/{userId}")
    @Operation(summary = "获取用户的角色列表", description = "根据用户ID获取用户的所有角色")
    public Result<List<RoleDTO>> getUserRoles(@PathVariable Long userId) {
        List<RoleDTO> roles = userService.getUserRolesByUserId(userId);
        return Result.success(roles);
    }

    /**
     * 移除用户的角色
     */
    @DeleteMapping("/{userId}/{roleId}")
    @Operation(summary = "移除用户的指定角色", description = "移除用户与指定角色的关联关系")
    public Result<Void> removeUserRole(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "角色ID") @PathVariable Long roleId) {
        userService.removeUserRole(userId, roleId);
        return Result.success("角色移除成功", null);
    }

    /**
     * 创建角色
     */
    @PostMapping
    @Operation(summary = "创建角色", description = "创建新的用户角色")
    public Result<RoleDTO> createRole(@Valid @RequestBody CreateRoleRequest request) {
        RoleDTO role = roleService.createRole(request);
        return Result.success("角色创建成功", role);
    }

    /**
     * 更新角色
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新角色", description = "更新指定的角色信息")
    public Result<RoleDTO> updateRole(@PathVariable Long id, @Valid @RequestBody UpdateRoleRequest request) {
        RoleDTO role = roleService.updateRole(id, request);
        return Result.success("角色更新成功", role);
    }
}

