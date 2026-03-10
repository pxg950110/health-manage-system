package com.health.usercenter.user.controller;

import com.health.common.dto.Result;
import com.health.usercenter.user.dto.CreateDepartmentRequest;
import com.health.usercenter.user.dto.DepartmentDTO;
import com.health.usercenter.user.dto.UpdateDepartmentRequest;
import com.health.usercenter.user.entity.UserDepartment;
import com.health.usercenter.user.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 科室管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
@Tag(name = "科室管理接口", description = "科室字典管理相关接口")
public class DepartmentController {

    private final DepartmentService departmentService;

    /**
     * 创建科室
     */
    @PostMapping
    @Operation(summary = "创建科室", description = "创建新的科室")
    public Result<DepartmentDTO> createDepartment(@Valid @RequestBody CreateDepartmentRequest request) {
        DepartmentDTO department = departmentService.createDepartment(request);
        return Result.success("科室创建成功", department);
    }

    /**
     * 获取所有科室
     */
    @GetMapping
    @Operation(summary = "获取所有科室", description = "获取系统中所有科室列表")
    public Result<List<DepartmentDTO>> getAllDepartments() {
        List<DepartmentDTO> departments = departmentService.getAllDepartments();
        return Result.success(departments);
    }

    /**
     * 获取启用的科室列表
     */
    @GetMapping("/enabled")
    @Operation(summary = "获取启用的科室", description = "获取所有启用状态的科室列表")
    public Result<List<DepartmentDTO>> getEnabledDepartments() {
        List<DepartmentDTO> departments = departmentService.getEnabledDepartments();
        return Result.success(departments);
    }

    /**
     * 分页查询科室
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询科室", description = "分页查询科室列表")
    public Result<Page<DepartmentDTO>> getDepartmentsPage(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<DepartmentDTO> departments = departmentService.getDepartments(pageable);
        return Result.success(departments);
    }

    /**
     * 根据ID获取科室
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取科室详情", description = "根据科室ID获取科室详细信息")
    public Result<DepartmentDTO> getDepartmentById(
            @Parameter(description = "科室ID") @PathVariable("id") Long id) {
        DepartmentDTO department = departmentService.getDepartmentById(id);
        return Result.success(department);
    }

    /**
     * 获取子科室
     */
    @GetMapping("/{id}/children")
    @Operation(summary = "获取子科室", description = "获取指定科室下的子科室列表")
    public Result<List<DepartmentDTO>> getSubDepartments(
            @Parameter(description = "父科室ID") @PathVariable("id") Long id) {
        List<DepartmentDTO> departments = departmentService.getSubDepartments(id);
        return Result.success(departments);
    }

    /**
     * 根据类型获取科室
     */
    @GetMapping("/type/{type}")
    @Operation(summary = "按类型获取科室", description = "根据科室类型获取科室列表")
    public Result<List<DepartmentDTO>> getDepartmentsByType(
            @Parameter(description = "科室类型") @PathVariable("type") String type) {
        List<DepartmentDTO> departments = departmentService.getDepartmentsByType(type);
        return Result.success(departments);
    }

    /**
     * 更新科室
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新科室", description = "更新指定的科室信息")
    public Result<DepartmentDTO> updateDepartment(
            @Parameter(description = "科室ID") @PathVariable("id") Long id,
            @Valid @RequestBody UpdateDepartmentRequest request) {
        DepartmentDTO department = departmentService.updateDepartment(id, request);
        return Result.success("科室更新成功", department);
    }

    /**
     * 删除科室
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除科室", description = "删除指定的科室")
    public Result<Void> deleteDepartment(@Parameter(description = "科室ID") @PathVariable("id") Long id) {
        departmentService.deleteDepartment(id);
        return Result.success("科室删除成功", null);
    }
}

