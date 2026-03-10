package com.health.support.metadata.controller;

import com.health.support.metadata.common.Result;
import com.health.support.metadata.dto.*;
import com.health.support.metadata.service.DatabaseImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据库表导入 Controller
 */
@Tag(name = "数据库表导入", description = "数据库表导入相关接口")
@RestController
@RequestMapping("/api/metadata/database")
@RequiredArgsConstructor
public class DatabaseImportController {

    private final DatabaseImportService databaseImportService;

    /**
     * 获取数据库中的所有表
     */
    @Operation(summary = "获取数据库中的所有表")
    @GetMapping("/tables")
    public Result<List<DatabaseTableDTO>> getDatabaseTables() {
        List<DatabaseTableDTO> tables = databaseImportService.getDatabaseTables();
        return Result.success(tables);
    }

    /**
     * 获取表的列信息
     */
    @Operation(summary = "获取表的列信息")
    @GetMapping("/tables/{tableName}/columns")
    public Result<List<DatabaseColumnDTO>> getTableColumns(
            @Parameter(description = "表名") @PathVariable String tableName) {
        List<DatabaseColumnDTO> columns = databaseImportService.getTableColumns(tableName);
        return Result.success(columns);
    }

    /**
     * 导入数据库表
     */
    @Operation(summary = "导入数据库表到元数据管理")
    @PostMapping("/import")
    public Result<MetadataTableDTO> importTable(@Valid @RequestBody ImportTableRequest request) {
        MetadataTableDTO table = databaseImportService.importTable(request);
        return Result.success("导入成功", table);
    }

    /**
     * 批量导入数据库表
     */
    @Operation(summary = "批量导入数据库表")
    @PostMapping("/batch-import")
    public Result<List<MetadataTableDTO>> batchImportTables(
            @RequestBody BatchImportRequest request) {
        List<MetadataTableDTO> tables = databaseImportService.batchImportTables(request.getTableNames());
        return Result.success("批量导入完成，共导入 " + tables.size() + " 个表", tables);
    }
}
