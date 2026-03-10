package com.health.usercenter.user.controller;

import com.health.common.dto.Result;
import com.health.usercenter.user.dto.CreateStaffRequest;
import com.health.usercenter.user.dto.StaffDTO;
import com.health.usercenter.user.dto.UpdateStaffRequest;
import com.health.usercenter.user.service.StaffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 员工管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
@Tag(name = "员工管理接口", description = "员工字典管理相关接口")
public class StaffController {

    private final StaffService staffService;

    /**
     * 创建员工
     */
    @PostMapping
    @Operation(summary = "创建员工", description = "创建新的员工")
    public Result<StaffDTO> createStaff(@Valid @RequestBody CreateStaffRequest request) {
        StaffDTO staff = staffService.createStaff(request);
        return Result.success("员工创建成功", staff);
    }

    /**
     * 获取所有员工
     */
    @GetMapping
    @Operation(summary = "获取所有员工", description = "获取系统中所有员工列表")
    public Result<List<StaffDTO>> getAllStaff() {
        List<StaffDTO> staffList = staffService.getAllStaff();
        return Result.success(staffList);
    }

    /**
     * 获取在职员工列表
     */
    @GetMapping("/active")
    @Operation(summary = "获取在职员工", description = "获取所有在职状态的员工列表")
    public Result<List<StaffDTO>> getActiveStaff() {
        List<StaffDTO> staffList = staffService.getActiveStaff();
        return Result.success(staffList);
    }

    /**
     * 分页查询员工
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询员工", description = "分页查询员工列表")
    public Result<Page<StaffDTO>> getStaffPage(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<StaffDTO> staffList = staffService.getStaff(pageable);
        return Result.success(staffList);
    }

    /**
     * 根据ID获取员工
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取员工详情", description = "根据员工ID获取员工详细信息")
    public Result<StaffDTO> getStaffById(
            @Parameter(description = "员工ID") @PathVariable("id") Long id) {
        StaffDTO staff = staffService.getStaffById(id);
        return Result.success(staff);
    }

    /**
     * 根据科室获取员工
     */
    @GetMapping("/department/{departmentId}")
    @Operation(summary = "按科室获取员工", description = "获取指定科室下的所有员工")
    public Result<List<StaffDTO>> getStaffByDepartment(
            @Parameter(description = "科室ID") @PathVariable("departmentId") Long departmentId) {
        List<StaffDTO> staffList = staffService.getStaffByDepartment(departmentId);
        return Result.success(staffList);
    }

    /**
     * 根据科室获取在职员工
     */
    @GetMapping("/department/{departmentId}/active")
    @Operation(summary = "按科室获取在职员工", description = "获取指定科室下的在职员工")
    public Result<List<StaffDTO>> getActiveStaffByDepartment(
            @Parameter(description = "科室ID") @PathVariable("departmentId") Long departmentId) {
        List<StaffDTO> staffList = staffService.getActiveStaffByDepartment(departmentId);
        return Result.success(staffList);
    }

    /**
     * 更新员工
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新员工", description = "更新指定的员工信息")
    public Result<StaffDTO> updateStaff(
            @Parameter(description = "员工ID") @PathVariable("id") Long id,
            @Valid @RequestBody UpdateStaffRequest request) {
        StaffDTO staff = staffService.updateStaff(id, request);
        return Result.success("员工更新成功", staff);
    }

    /**
     * 删除员工
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除员工", description = "删除指定的员工")
    public Result<Void> deleteStaff(@Parameter(description = "员工ID") @PathVariable("id") Long id) {
        staffService.deleteStaff(id);
        return Result.success("员工删除成功", null);
    }
}

