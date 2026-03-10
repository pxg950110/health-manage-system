package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import com.health.usercenter.management.dto.DashboardDTO;
import com.health.usercenter.management.dto.DashboardDTO.*;
import com.health.usercenter.management.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 仪表盘控制器
 */
@Slf4j
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Tag(name = "仪表盘接口", description = "首页仪表盘数据相关接口")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * 获取仪表盘完整数据
     */
    @GetMapping
    @Operation(summary = "获取仪表盘数据", description = "获取首页仪表盘的完整统计数据")
    public Result<DashboardDTO> getDashboardData() {
        log.info("获取仪表盘数据");
        DashboardDTO data = dashboardService.getDashboardData();
        return Result.success("获取成功", data);
    }

    /**
     * 获取概览统计
     */
    @GetMapping("/overview")
    @Operation(summary = "获取概览统计", description = "获取患者总数、今日新增、待随访、高风险等概览数据")
    public Result<OverviewStats> getOverviewStats() {
        log.info("获取概览统计");
        OverviewStats stats = dashboardService.getOverviewStats();
        return Result.success("获取成功", stats);
    }

    /**
     * 获取患者分布统计
     */
    @GetMapping("/patient-distribution")
    @Operation(summary = "获取患者分布", description = "获取按状态、风险等级、性别、年龄分布的患者统计数据")
    public Result<PatientDistribution> getPatientDistribution() {
        log.info("获取患者分布统计");
        PatientDistribution distribution = dashboardService.getPatientDistribution();
        return Result.success("获取成功", distribution);
    }

    /**
     * 获取慢病统计
     */
    @GetMapping("/chronic-stats")
    @Operation(summary = "获取慢病统计", description = "获取各类慢性病患者数量和控制率统计")
    public Result<List<ChronicDiseaseStat>> getChronicDiseaseStats() {
        log.info("获取慢病统计");
        List<ChronicDiseaseStat> stats = dashboardService.getChronicDiseaseStats();
        return Result.success("获取成功", stats);
    }

    /**
     * 获取待办事项
     */
    @GetMapping("/todos")
    @Operation(summary = "获取待办事项", description = "获取当前用户的待办事项列表")
    public Result<List<TodoItem>> getTodoList() {
        log.info("获取待办事项");
        List<TodoItem> todos = dashboardService.getTodoList();
        return Result.success("获取成功", todos);
    }

    /**
     * 获取健康预警
     */
    @GetMapping("/alerts")
    @Operation(summary = "获取健康预警", description = "获取高风险患者健康预警信息")
    public Result<List<HealthAlert>> getHealthAlerts() {
        log.info("获取健康预警");
        List<HealthAlert> alerts = dashboardService.getHealthAlerts();
        return Result.success("获取成功", alerts);
    }

    /**
     * 获取最近活动
     */
    @GetMapping("/activities")
    @Operation(summary = "获取最近活动", description = "获取系统最近活动记录")
    public Result<List<RecentActivity>> getRecentActivities(
            @Parameter(description = "返回记录数量") @RequestParam(defaultValue = "10") Integer limit) {
        log.info("获取最近活动，limit={}", limit);
        List<RecentActivity> activities = dashboardService.getRecentActivities(limit);
        return Result.success("获取成功", activities);
    }
}

