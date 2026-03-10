package com.health.usercenter.user.controller;

import com.health.common.dto.Result;
import com.health.usercenter.user.dto.CreateRoleRequest;
import com.health.usercenter.user.dto.RoleDTO;
import com.health.usercenter.user.dto.UpdateRoleRequest;
import com.health.usercenter.user.entity.Role;
import com.health.usercenter.user.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
@Tag(name = "角色管理接口", description = "角色和权限管理相关接口")
public class RoleController {

    private final RoleService roleService;

    /**
     * 创建角色
     */
    @PostMapping
    @Operation(summary = "创建角色", description = "创建新的角色")
    public Result<RoleDTO> createRole(@Valid @RequestBody CreateRoleRequest request) {
        RoleDTO role = roleService.createRole(request);
        return Result.success("角色创建成功", role);
    }

    /**
     * 获取所有角色
     */
    @GetMapping
    @Operation(summary = "获取所有角色", description = "获取系统中所有角色列表")
    public Result<List<RoleDTO>> getAllRoles() {
        List<RoleDTO> roles = roleService.getAllRoles();
        return Result.success(roles);
    }

    /**
     * 根据ID获取角色
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取角色详情", description = "根据角色ID获取角色详细信息")
    public Result<RoleDTO> getRoleById(
            @Parameter(description = "角色ID") @PathVariable Long id) {
        RoleDTO role = roleService.getRoleById(id);
        return Result.success(role);
    }

    /**
     * 更新角色
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新角色", description = "更新指定的角色信息")
    public Result<RoleDTO> updateRole(
            @Parameter(description = "角色ID") @PathVariable Long id,
            @Valid @RequestBody UpdateRoleRequest request) {
        RoleDTO role = roleService.updateRole(id, request);
        return Result.success("角色更新成功", role);
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色", description = "删除指定的角色")
    public Result<Void> deleteRole(@Parameter(description = "角色ID") @PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success("角色删除成功", null);
    }
}

