package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import com.health.usercenter.management.entity.AIUsageLog;
import com.health.usercenter.management.service.AIUsageLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI使用日志Controller
 */
@Tag(name = "AI使用日志", description = "AI服务使用日志查询接口")
@RestController
@RequestMapping("/management/ai-usage")
@RequiredArgsConstructor
public class AIUsageLogController {

    private final AIUsageLogService logService;

    @Operation(summary = "获取用户AI使用日志", description = "获取指定用户的AI使用日志")
    @GetMapping("/user/{userId}")
    public Result<List<AIUsageLog>> getUserLogs(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<AIUsageLog> logs = logService.getUserLogs(userId);
        return Result.success(logs);
    }

    @Operation(summary = "获取会话AI使用日志", description = "获取指定会话的AI使用日志")
    @GetMapping("/session/{sessionId}")
    public Result<List<AIUsageLog>> getSessionLogs(
            @Parameter(description = "会话ID") @PathVariable String sessionId) {
        List<AIUsageLog> logs = logService.getSessionLogs(sessionId);
        return Result.success(logs);
    }

    @Operation(summary = "获取AI使用统计", description = "获取AI使用统计数据")
    @GetMapping("/statistics")
    public Result<AIUsageLogService.UsageStatistics> getStatistics(
            @Parameter(description = "用户ID（可选，不传则返回全局统计）") @RequestParam(required = false) Long userId) {
        AIUsageLogService.UsageStatistics stats = logService.getStatistics(userId);
        return Result.success(stats);
    }

    @Operation(summary = "获取时间范围内的日志", description = "获取指定时间范围内的AI使用日志")
    @GetMapping("/range")
    public Result<List<AIUsageLog>> getLogsBetween(
            @Parameter(description = "开始时间") @RequestParam String start,
            @Parameter(description = "结束时间") @RequestParam String end) {
        try {
            LocalDateTime startTime = LocalDateTime.parse(start);
            LocalDateTime endTime = LocalDateTime.parse(end);
            List<AIUsageLog> logs = logService.getLogsBetween(startTime, endTime);
            return Result.success(logs);
        } catch (Exception e) {
            return Result.error("时间格式错误，请使用ISO格式: yyyy-MM-ddTHH:mm:ss");
        }
    }

    @Operation(summary = "获取最近的失败记录", description = "获取最近10条失败的AI调用记录")
    @GetMapping("/failures")
    public Result<List<AIUsageLog>> getRecentFailures() {
        List<AIUsageLog> logs = logService.getRecentFailures();
        return Result.success(logs);
    }
}

