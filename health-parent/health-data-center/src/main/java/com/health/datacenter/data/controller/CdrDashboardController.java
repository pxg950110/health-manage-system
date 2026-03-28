package com.health.datacenter.data.controller;

import com.health.common.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CDR仪表盘控制器
 * 提供CDR数据概览、同步状态和最近活动等接口
 */
@Slf4j
@RestController
@RequestMapping("/cdr/dashboard")
@RequiredArgsConstructor
@Tag(name = "CDR仪表盘接口", description = "提供CDR数据概览、同步状态等仪表盘功能")
public class CdrDashboardController {

    /**
     * 获取CDR仪表盘概览数据
     */
    @GetMapping
    @Operation(summary = "获取CDR仪表盘概览", description = "获取CDR各类数据的记录总数、同步状态和最近活动")
    public Result<Map<String, Object>> getDashboard() {
        log.info("获取CDR仪表盘概览数据");

        Map<String, Object> dashboard = new HashMap<>();

        // 各类别记录总数
        Map<String, Long> totalRecords = new HashMap<>();
        totalRecords.put("diagnoses", 0L);
        totalRecords.put("labReports", 0L);
        totalRecords.put("prescriptions", 0L);
        totalRecords.put("exams", 0L);
        dashboard.put("totalRecords", totalRecords);

        // 同步状态摘要
        Map<String, Object> syncStatus = new HashMap<>();
        syncStatus.put("lastSyncTime", LocalDateTime.now().toString());
        syncStatus.put("status", "idle");
        syncStatus.put("pendingCount", 0);
        syncStatus.put("failedCount", 0);
        dashboard.put("syncStatus", syncStatus);

        // 最近活动列表（空列表）
        List<Map<String, Object>> recentActivity = new ArrayList<>();
        dashboard.put("recentActivity", recentActivity);

        return Result.success(dashboard);
    }
}
