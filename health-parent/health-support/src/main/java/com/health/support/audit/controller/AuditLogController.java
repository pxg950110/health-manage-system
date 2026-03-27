package com.health.support.audit.controller;

import com.health.support.audit.dto.ConfigChangeLogDTO;
import com.health.support.audit.service.AuditService;
import com.health.support.metadata.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 配置审计日志 Controller
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
@Tag(name = "配置审计日志", description = "配置变更审计日志接口")
@RestController
@RequestMapping("/api/config-center/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditService auditService;

    /**
     * 查询变更日志
     */
    @Operation(summary = "查询变更日志")
    @GetMapping
    public Result<Page<ConfigChangeLogDTO>> queryLogs(
            @Parameter(description = "模块") @RequestParam(required = false) String module,
            @Parameter(description = "实体类型") @RequestParam(required = false) String entityType,
            @Parameter(description = "操作人") @RequestParam(required = false) String operator,
            @Parameter(description = "开始时间") @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("operatedAt").descending());
        Page<ConfigChangeLogDTO> logs = auditService.queryLogs(module, entityType, operator, startTime, endTime, pageable);
        return Result.success(logs);
    }

    /**
     * 查询实体的变更历史
     */
    @Operation(summary = "查询实体变更历史")
    @GetMapping("/entity/{entityType}/{entityId}")
    public Result<Page<ConfigChangeLogDTO>> getEntityHistory(
            @Parameter(description = "实体类型") @PathVariable String entityType,
            @Parameter(description = "实体ID") @PathVariable String entityId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("operatedAt").descending());
        Page<ConfigChangeLogDTO> logs = auditService.getEntityHistory(entityType, entityId, pageable);
        return Result.success(logs);
    }

    /**
     * 查询最近的变更日志
     */
    @Operation(summary = "查询最近变更日志")
    @GetMapping("/recent")
    public Result<Page<ConfigChangeLogDTO>> getRecentLogs(
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("operatedAt").descending());
        Page<ConfigChangeLogDTO> logs = auditService.getRecentLogs(pageable);
        return Result.success(logs);
    }

    /**
     * 获取模块统计
     */
    @Operation(summary = "获取模块统计")
    @GetMapping("/stats/{module}")
    public Result<Long> getModuleStats(
            @Parameter(description = "模块") @PathVariable String module) {
        long count = auditService.getModuleStats(module);
        return Result.success(count);
    }
}
