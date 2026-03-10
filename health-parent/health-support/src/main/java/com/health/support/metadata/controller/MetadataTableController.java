package com.health.support.metadata.controller;

import com.health.support.metadata.common.Result;
import com.health.support.metadata.dto.CreateMetadataTableRequest;
import com.health.support.metadata.dto.MetadataTableDTO;
import com.health.support.metadata.dto.SyncResult;
import com.health.support.metadata.dto.TableStatisticsDTO;
import com.health.support.metadata.service.MetadataTableService;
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
@RequestMapping("/api/metadata")
@RequiredArgsConstructor
public class MetadataTableController {

    private final MetadataTableService tableService;

    /**
     * 获取表统计信息 - 必须在 /tables 之前
     */
    @Operation(summary = "获取表统计信息")
    @GetMapping(path = { "/stats", "/statistics" })
    public Result<TableStatisticsDTO> getStatistics() {
        TableStatisticsDTO statistics = tableService.getStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取所有元数据表
     */
    @Operation(summary = "获取所有元数据表")
    @GetMapping("/tables")
    public Result<List<MetadataTableDTO>> getAllTables() {
        List<MetadataTableDTO> tables = tableService.getAllTables();
        return Result.success(tables);
    }

    /**
     * 创建元数据表
     */
    @Operation(summary = "创建元数据表")
    @PostMapping("/tables")
    public Result<MetadataTableDTO> createTable(@Valid @RequestBody CreateMetadataTableRequest request) {
        MetadataTableDTO table = tableService.createTable(request);
        return Result.success("创建成功", table);
    }

    /**
     * 更新元数据表
     */
    @Operation(summary = "更新元数据表")
    @PutMapping("/tables/{id}")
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
    @GetMapping("/tables/{id}")
    public Result<MetadataTableDTO> getTableById(
            @Parameter(description = "表ID") @PathVariable Long id) {
        MetadataTableDTO table = tableService.getTableById(id);
        return Result.success(table);
    }

    /**
     * 根据表编码获取元数据表
     */
    @Operation(summary = "根据表编码获取元数据表")
    @GetMapping("/tables/code/{tableCode}")
    public Result<MetadataTableDTO> getTableByCode(
            @Parameter(description = "表编码") @PathVariable String tableCode) {
        MetadataTableDTO table = tableService.getTableByCode(tableCode);
        return Result.success(table);
    }

    /**
     * 根据模块获取元数据表列表
     */
    @Operation(summary = "根据模块获取元数据表列表")
    @GetMapping("/tables/module/{moduleCode}")
    public Result<List<MetadataTableDTO>> getTablesByModule(
            @Parameter(description = "模块编码") @PathVariable String moduleCode) {
        List<MetadataTableDTO> tables = tableService.getTablesByModule(moduleCode);
        return Result.success(tables);
    }

    /**
     * 根据状态获取元数据表列表
     */
    @Operation(summary = "根据状态获取元数据表列表")
    @GetMapping("/tables/status/{status}")
    public Result<List<MetadataTableDTO>> getTablesByStatus(
            @Parameter(description = "状态: draft/published/archived") @PathVariable String status) {
        List<MetadataTableDTO> tables = tableService.getTablesByStatus(status);
        return Result.success(tables);
    }

    /**
     * 获取已发布的表列表
     */
    @Operation(summary = "获取已发布的表列表")
    @GetMapping("/tables/published")
    public Result<List<MetadataTableDTO>> getPublishedTables() {
        List<MetadataTableDTO> tables = tableService.getPublishedTables();
        return Result.success(tables);
    }

    /**
     * 搜索元数据表
     */
    @Operation(summary = "搜索元数据表")
    @GetMapping("/tables/search")
    public Result<List<MetadataTableDTO>> searchTables(
            @Parameter(description = "搜索关键词") @RequestParam String keyword) {
        List<MetadataTableDTO> tables = tableService.searchTables(keyword);
        return Result.success(tables);
    }

    /**
     * 发布元数据表
     */
    @Operation(summary = "发布元数据表")
    @PutMapping("/tables/{id}/publish")
    public Result<MetadataTableDTO> publishTable(
            @Parameter(description = "表ID") @PathVariable Long id) {
        MetadataTableDTO table = tableService.publishTable(id);
        return Result.success("发布成功", table);
    }

    /**
     * 归档元数据表
     */
    @Operation(summary = "归档元数据表")
    @PutMapping("/tables/{id}/archive")
    public Result<MetadataTableDTO> archiveTable(
            @Parameter(description = "表ID") @PathVariable Long id) {
        MetadataTableDTO table = tableService.archiveTable(id);
        return Result.success("归档成功", table);
    }

    /**
     * 删除元数据表
     */
    @Operation(summary = "删除元数据表")
    @DeleteMapping("/tables/{id}")
    public Result<Void> deleteTable(
            @Parameter(description = "表ID") @PathVariable Long id) {
        tableService.deleteTable(id);
        return Result.success("删除成功", null);
    }

    /**
     * 克隆元数据表
     */
    @Operation(summary = "克隆元数据表")
    @PostMapping("/tables/{id}/clone")
    public Result<MetadataTableDTO> cloneTable(
            @Parameter(description = "表ID") @PathVariable Long id,
            @Parameter(description = "新版本号") @RequestParam(required = false) String newVersion) {
        MetadataTableDTO table = tableService.cloneTable(id, newVersion);
        return Result.success("克隆成功", table);
    }

    /**
     * 获取表的版本历史
     */
    @Operation(summary = "获取表的版本历史")
    @GetMapping("/tables/{id}/versions")
    public Result<List<MetadataTableDTO>> getTableVersions(
            @Parameter(description = "表ID") @PathVariable Long id) {
        List<MetadataTableDTO> versions = tableService.getTableVersions(id);
        return Result.success(versions);
    }

    /**
     * 同步表结构到数据库
     */
    @Operation(summary = "同步表结构到数据库")
    @PostMapping("/tables/{id}/sync")
    public Result<SyncResult> syncToDatabase(
            @Parameter(description = "表ID") @PathVariable Long id) {
        SyncResult result = tableService.syncToDatabase(id);
        return Result.success("同步成功", result);
    }
}
