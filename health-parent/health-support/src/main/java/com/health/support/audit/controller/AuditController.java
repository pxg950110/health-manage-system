package com.health.support.audit.controller;

import com.health.support.audit.dto.ConfigChangeLogDTO;
import com.health.support.audit.service.AuditService;
import com.health.support.metadata.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审计日志 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/config-center/audit")
@RequiredArgsConstructor
@Tag(name = "审计日志", description = "配置变更审计日志管理")
public class AuditController {

    private final AuditService auditService;

    @Operation(summary = "查询变更日志", description = "分页查询配置变更日志")
    @GetMapping("/logs")
    public Result<Page<ConfigChangeLogDTO>> searchLogs(
            @Parameter(description = "模块") @RequestParam(required = false) String module,
            @Parameter(description = "实体类型") @RequestParam(required = false) String entityType,
            @Parameter(description = "操作类型") @RequestParam(required = false) String action,
            @Parameter(description = "操作人ID") @RequestParam(required = false) Long operatorId,
            @Parameter(description = "开始时间") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ConfigChangeLogDTO> result = auditService.search(
                module, entityType, action, operatorId, startTime, endTime, pageable);
        return Result.success(result);
    }

    @Operation(summary = "获取实体变更历史", description = "获取指定实体的变更历史记录")
    @GetMapping("/entity-history")
    public Result<List<ConfigChangeLogDTO>> getEntityHistory(
            @Parameter(description = "实体类型") @RequestParam String entityType,
            @Parameter(description = "实体ID") @RequestParam String entityId) {

        List<ConfigChangeLogDTO> history = auditService.getEntityHistory(entityType, entityId);
        return Result.success(history);
    }

    @Operation(summary = "获取最近变更", description = "获取指定模块的最近变更记录")
    @GetMapping("/recent-changes")
    public Result<List<ConfigChangeLogDTO>> getRecentChanges(
            @Parameter(description = "模块") @RequestParam String module,
            @Parameter(description = "数量限制") @RequestParam(defaultValue = "50") int limit) {

        List<ConfigChangeLogDTO> changes = auditService.getRecentChanges(module, limit);
        return Result.success(changes);
    }
}
