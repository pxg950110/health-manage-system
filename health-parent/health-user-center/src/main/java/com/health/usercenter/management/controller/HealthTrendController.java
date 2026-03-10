package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import com.health.usercenter.management.dto.HealthTrendDTO;
import com.health.usercenter.management.service.HealthTrendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 健康趋势图表Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/health/trend")
@Tag(name = "健康趋势图表", description = "健康数据趋势图表接口")
public class HealthTrendController {

    @Autowired
    private HealthTrendService healthTrendService;

    @GetMapping("/blood-pressure/{patientId}")
    @Operation(summary = "获取血压趋势数据")
    public Result<List<HealthTrendDTO>> getBloodPressureTrend(
            @PathVariable String patientId,
            @RequestParam(defaultValue = "7") Integer days) {
        
        List<HealthTrendDTO> trend = healthTrendService.getBloodPressureTrend(patientId, days);
        return Result.success(trend);
    }

    @GetMapping("/blood-sugar/{patientId}")
    @Operation(summary = "获取血糖趋势数据")
    public Result<List<HealthTrendDTO>> getBloodSugarTrend(
            @PathVariable String patientId,
            @RequestParam(defaultValue = "7") Integer days) {
        
        List<HealthTrendDTO> trend = healthTrendService.getBloodSugarTrend(patientId, days);
        return Result.success(trend);
    }

    @GetMapping("/heart-rate/{patientId}")
    @Operation(summary = "获取心率趋势数据")
    public Result<List<HealthTrendDTO>> getHeartRateTrend(
            @PathVariable String patientId,
            @RequestParam(defaultValue = "7") Integer days) {
        
        List<HealthTrendDTO> trend = healthTrendService.getHeartRateTrend(patientId, days);
        return Result.success(trend);
    }

    @GetMapping("/weight/{patientId}")
    @Operation(summary = "获取体重趋势数据")
    public Result<List<HealthTrendDTO>> getWeightTrend(
            @PathVariable String patientId,
            @RequestParam(defaultValue = "30") Integer days) {
        
        List<HealthTrendDTO> trend = healthTrendService.getWeightTrend(patientId, days);
        return Result.success(trend);
    }

    @GetMapping("/statistics/{patientId}")
    @Operation(summary = "获取健康数据统计")
    public Result<Map<String, Object>> getHealthStatistics(
            @PathVariable String patientId,
            @RequestParam(defaultValue = "30") Integer days) {
        
        Map<String, Object> stats = healthTrendService.getHealthStatistics(patientId, days);
        return Result.success(stats);
    }
}

