package com.health.metadata.controller;

import com.health.metadata.common.Result;
import com.health.metadata.dto.CreateMetadataTableRequest;
import com.health.metadata.dto.MetadataTableDTO;
import com.health.metadata.service.MetadataTableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 元数据表管理 Controller
 */
@Tag(name = "元数据表管理", description = "元数据表相关接口")
@RestController
@RequestMapping("/api/metadata/tables")
@RequiredArgsConstructor
public class MetadataTableController {

    private final MetadataTableService tableService;

    /**
     * 创建元数据表
     */
    @Operation(summary = "创建元数据表")
    @PostMapping
    public Result<MetadataTableDTO> createTable(@Valid @RequestBody CreateMetadataTableRequest request) {
        MetadataTableDTO table = tableService.createTable(request);
        return Result.success("创建成功", table);
    }

    /**
     * 更新元数据表
     */
    @Operation(summary = "更新元数据表")
    @PutMapping("/{id}")
    public Result<MetadataTableDTO> updateTable(
            @Parameter(description = "表ID") @PathVariable Long id,
            @Valid @RequestBody CreateMetadataTableRequest request) {
        MetadataTableDTO table = tableService.updateTable(id, request);
        return Result.success("更新成功", table);
    }

    /**
     * 根据ID获取元数据表
     */
    @Operation(summary = "根据ID获取元数据表")
    @GetMapping("/{id}")
    public Result<MetadataTableDTO> getTableById(
            @Parameter(description = "表ID") @PathVariable Long id) {
        MetadataTableDTO table = tableService.getTableById(id);
        return Result.success(table);
    }

    /**
     * 根据表编码获取元数据表
     */
    @Operation(summary = "根据表编码获取元数据表")
    @GetMapping("/code/{tableCode}")
    public Result<MetadataTableDTO> getTableByCode(
            @Parameter(description = "表编码") @PathVariable String tableCode) {
        MetadataTableDTO table = tableService.getTableByCode(tableCode);
        return Result.success(table);
    }

    /**
     * 获取所有元数据表
     */
    @Operation(summary = "获取所有元数据表")
    @GetMapping
    public Result<List<MetadataTableDTO>> getAllTables() {
        List<MetadataTableDTO> tables = tableService.getAllTables();
        return Result.success(tables);
    }

    /**
     * 根据模块获取元数据表列表
     */
    @Operation(summary = "根据模块获取元数据表列表")
    @GetMapping("/module/{moduleCode}")
    public Result<List<MetadataTableDTO>> getTablesByModule(
            @Parameter(description = "模块编码") @PathVariable String moduleCode) {
        List<MetadataTableDTO> tables = tableService.getTablesByModule(moduleCode);
        return Result.success(tables);
    }

    /**
     * 根据状态获取元数据表列表
     */
    @Operation(summary = "根据状态获取元数据表列表")
    @GetMapping("/status/{status}")
    public Result<List<MetadataTableDTO>> getTablesByStatus(
            @Parameter(description = "状态: draft/published/archived") @PathVariable String status) {
        List<MetadataTableDTO> tables = tableService.getTablesByStatus(status);
        return Result.success(tables);
    }

    /**
     * 获取已发布的表列表
     */
    @Operation(summary = "获取已发布的表列表")
    @GetMapping("/published")
    public Result<List<MetadataTableDTO>> getPublishedTables() {
        List<MetadataTableDTO> tables = tableService.getPublishedTables();
        return Result.success(tables);
    }

    /**
     * 搜索元数据表
     */
    @Operation(summary = "搜索元数据表")
    @GetMapping("/search")
    public Result<List<MetadataTableDTO>> searchTables(
            @Parameter(description = "搜索关键词") @RequestParam String keyword) {
        List<MetadataTableDTO> tables = tableService.searchTables(keyword);
        return Result.success(tables);
    }

    /**
     * 发布元数据表
     */
    @Operation(summary = "发布元数据表")
    @PutMapping("/{id}/publish")
    public Result<MetadataTableDTO> publishTable(
            @Parameter(description = "表ID") @PathVariable Long id) {
        MetadataTableDTO table = tableService.publishTable(id);
        return Result.success("发布成功", table);
    }

    /**
     * 归档元数据表
     */
    @Operation(summary = "归档元数据表")
    @PutMapping("/{id}/archive")
    public Result<MetadataTableDTO> archiveTable(
            @Parameter(description = "表ID") @PathVariable Long id) {
        MetadataTableDTO table = tableService.archiveTable(id);
        return Result.success("归档成功", table);
    }

    /**
     * 删除元数据表
     */
    @Operation(summary = "删除元数据表")
    @DeleteMapping("/{id}")
    public Result<Void> deleteTable(
            @Parameter(description = "表ID") @PathVariable Long id) {
        tableService.deleteTable(id);
        return Result.success("删除成功", null);
    }
}
