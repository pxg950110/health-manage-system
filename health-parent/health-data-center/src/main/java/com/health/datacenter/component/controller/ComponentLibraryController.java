package com.health.datacenter.component.controller;

import com.health.common.dto.Result;
import com.health.datacenter.component.dto.ComponentLibraryDTO;
import com.health.datacenter.component.dto.CreateComponentRequest;
import com.health.datacenter.component.dto.UpdateComponentRequest;
import com.health.datacenter.component.entity.ComponentLibrary.ComponentStatus;
import com.health.datacenter.component.entity.ComponentLibrary.ComponentType;
import com.health.datacenter.component.service.ComponentLibraryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 组件库管理接口
 */
@Tag(name = "组件库管理", description = "组件库配置管理接口")
@RestController
@RequestMapping("/chronic-disease-config/component-library")
public class ComponentLibraryController {

    private final ComponentLibraryService service;

    public ComponentLibraryController(ComponentLibraryService service) {
        this.service = service;
    }

    /**
     * 获取所有组件（不限状态）
     */
    @Operation(summary = "获取所有组件", description = "获取所有组件库配置，不限发布状态")
    @GetMapping("/all")
    public Result<List<ComponentLibraryDTO>> getAll() {
        return Result.success(service.getAll());
    }

    /**
     * 获取所有已发布组件
     * 前端初始化时调用，获取所有可用的组件配置
     */
    @Operation(summary = "获取所有已发布组件", description = "前端初始化时调用，获取所有可用的组件配置")
    @GetMapping("/published")
    public Result<List<ComponentLibraryDTO>> getAllPublished() {
        return Result.success(service.getAllPublished());
    }

    /**
     * 根据疾病获取组件
     */
    @Operation(summary = "根据疾病获取组件", description = "获取适用于指定疾病的所有组件")
    @GetMapping("/disease/{diseaseCode}")
    public Result<List<ComponentLibraryDTO>> getByDisease(
            @Parameter(description = "疾病代码") @PathVariable String diseaseCode) {
        return Result.success(service.getComponentsForDisease(diseaseCode));
    }

    /**
     * 根据类型获取组件
     */
    @Operation(summary = "根据类型获取组件", description = "获取指定类型的所有组件")
    @GetMapping("/type/{type}")
    public Result<List<ComponentLibraryDTO>> getByType(
            @Parameter(description = "组件类型") @PathVariable ComponentType type) {
        return Result.success(service.getByType(type));
    }

    /**
     * 分页查询组件
     */
    @Operation(summary = "分页查询组件", description = "支持按类型和状态筛选")
    @GetMapping("/search")
    public Result<Page<ComponentLibraryDTO>> search(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "组件类型") @RequestParam(required = false) ComponentType type,
            @Parameter(description = "状态") @RequestParam(required = false) ComponentStatus status) {
        return Result.success(service.search(page, size, type, status));
    }

    /**
     * 获取组件详情
     */
    @Operation(summary = "获取组件详情", description = "根据ID获取组件详情")
    @GetMapping("/{id}")
    public Result<ComponentLibraryDTO> getById(
            @Parameter(description = "组件ID") @PathVariable Long id) {
        return Result.success(service.getById(id));
    }

    /**
     * 根据代码获取组件
     */
    @Operation(summary = "根据代码获取组件", description = "根据组件代码获取详情")
    @GetMapping("/code/{code}")
    public Result<ComponentLibraryDTO> getByCode(
            @Parameter(description = "组件代码") @PathVariable String code) {
        return Result.success(service.getByCode(code));
    }

    /**
     * 创建组件
     */
    @Operation(summary = "创建组件", description = "创建新的组件配置")
    @PostMapping
    public Result<ComponentLibraryDTO> create(@Valid @RequestBody CreateComponentRequest request) {
        return Result.success(service.create(request));
    }

    /**
     * 更新组件
     */
    @Operation(summary = "更新组件", description = "更新组件配置信息")
    @PutMapping("/{id}")
    public Result<ComponentLibraryDTO> update(
            @Parameter(description = "组件ID") @PathVariable Long id,
            @RequestBody UpdateComponentRequest request) {
        return Result.success(service.update(id, request));
    }

    /**
     * 删除组件
     */
    @Operation(summary = "删除组件", description = "删除指定的组件配置")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "组件ID") @PathVariable Long id) {
        service.delete(id);
        return Result.success();
    }

    /**
     * 更新组件状态
     */
    @Operation(summary = "更新组件状态", description = "更新组件的发布状态")
    @PatchMapping("/{id}/status")
    public Result<ComponentLibraryDTO> updateStatus(
            @Parameter(description = "组件ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam ComponentStatus status) {
        return Result.success(service.updateStatus(id, status));
    }

    /**
     * 获取统计信息
     */
    @Operation(summary = "获取统计信息", description = "获取组件库统计数据")
    @GetMapping("/statistics")
    public Result<ComponentLibraryService.ComponentStats> getStatistics() {
        return Result.success(service.getStats());
    }
}
