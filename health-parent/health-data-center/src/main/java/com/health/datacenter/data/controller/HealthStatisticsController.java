package com.health.datacenter.data.controller;

import com.health.common.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.health.datacenter.data.dto.*;
import com.health.datacenter.data.service.HealthStatisticsService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 健康数据统计控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@Tag(name = "健康数据统计接口", description = "健康数据统计和趋势分析相关接口")
public class HealthStatisticsController {

    private final HealthStatisticsService healthStatisticsService;

    /**
     * 获取健康数据统计
     */
    @PostMapping
    @Operation(summary = "获取健康数据统计", description = "获取指定时间范围内的健康数据统计信息")
    public Result<HealthStatisticsDTO> getHealthStatistics(@Valid @RequestBody StatisticsRequest request) {
        HealthStatisticsDTO statistics = healthStatisticsService.getHealthStatistics(request);
        return Result.success("获取统计数据成功", statistics);
    }

    /**
     * 获取特定指标的统计数据
     */
    @GetMapping("/metrics/{dataType}")
    @Operation(summary = "获取指标统计", description = "获取特定数据类型的指标统计信息")
    public Result<MetricStatisticsDTO> getMetricStatistics(
            @Parameter(description = "数据类型") @PathVariable String dataType,
            @Parameter(description = "指标名称") @RequestParam String metricName) {

        MetricStatisticsDTO statistics = healthStatisticsService.getMetricStatistics(dataType, metricName);
        return Result.success("获取指标统计成功", statistics);
    }

    /**
     * 获取趋势对比数据
     */
    @GetMapping("/trends/{dataType}")
    @Operation(summary = "获取趋势对比", description = "获取当前周期与上周期的趋势对比数据")
    public Result<Map<String, Object>> getTrendComparison(
            @Parameter(description = "数据类型") @PathVariable String dataType,
            @Parameter(description = "指标名称") @RequestParam String metricName,
            @Parameter(description = "时间粒度（daily, weekly, monthly）") @RequestParam(defaultValue = "weekly") String granularity) {

        Map<String, Object> comparison = healthStatisticsService.getTrendComparison(dataType, metricName, granularity);
        return Result.success("获取趋势对比成功", comparison);
    }

    /**
     * 获取概要统计（快速接口）
     */
    @GetMapping("/summary")
    @Operation(summary = "获取概要统计", description = "获取用户健康数据的快速概要")
    public Result<Map<String, Object>> getSummary(
            @Parameter(description = "天数范围") @RequestParam(defaultValue = "30") Integer days) {

        StatisticsRequest request = StatisticsRequest.builder()
                .timeGranularity("daily")
                .includeTrends(true)
                .compareWithPrevious(true)
                .build();

        HealthStatisticsDTO statistics = healthStatisticsService.getHealthStatistics(request);

        Map<String, Object> summary = Map.of(
                "totalRecords", statistics.getTotalRecords(),
                "healthScore", statistics.getHealthScore(),
                "summary", statistics.getSummary(),
                "abnormalCount", statistics.getAbnormalMetricsCount(),
                "normalCount", statistics.getNormalMetricsCount()
        );

        return Result.success("获取概要成功", summary);
    }
}

