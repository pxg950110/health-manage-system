package com.health.datacenter.data.controller;

import com.health.common.dto.Result;
import com.health.datacenter.data.dto.HealthIndicatorEvaluationResult;
import com.health.datacenter.data.dto.HealthIndicatorStandardDTO;
import com.health.datacenter.data.service.HealthIndicatorStandardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 健康指标标准控制器
 */
@Slf4j
@RestController
@RequestMapping("/health/indicators")
@RequiredArgsConstructor
@Tag(name = "健康指标接口", description = "健康指标标准相关接口")
public class HealthIndicatorController {

    private final HealthIndicatorStandardService indicatorStandardService;

    /**
     * 获取所有指标标准
     */
    @GetMapping
    @Operation(summary = "获取所有指标标准", description = "获取系统中所有健康指标标准列表")
    public Result<List<HealthIndicatorStandardDTO>> getAllStandards() {
        List<HealthIndicatorStandardDTO> standards = indicatorStandardService.getAllStandards();
        return Result.success(standards);
    }

    /**
     * 根据编码获取指标标准
     */
    @GetMapping("/code/{code}")
    @Operation(summary = "按编码获取指标标准", description = "根据指标编码获取标准")
    public Result<HealthIndicatorStandardDTO> getStandardByCode(
            @Parameter(description = "指标编码") @PathVariable String code) {
        HealthIndicatorStandardDTO standard = indicatorStandardService.getStandardByCode(code);
        return Result.success(standard);
    }

    /**
     * 按分类获取指标标准
     */
    @GetMapping("/category/{category}")
    @Operation(summary = "按分类获取指标标准", description = "根据指标分类获取标准列表")
    public Result<List<HealthIndicatorStandardDTO>> getStandardsByCategory(
            @Parameter(description = "指标分类") @PathVariable String category) {
        List<HealthIndicatorStandardDTO> standards = indicatorStandardService.getStandardsByCategory(category);
        return Result.success(standards);
    }

    /**
     * 评估指标值
     */
    @PostMapping("/evaluate")
    @Operation(summary = "评估指标值", description = "评估检测值是否在正常范围内")
    public Result<HealthIndicatorEvaluationResult> evaluateValue(
            @Parameter(description = "指标ID") @RequestParam Long indicatorId,
            @Parameter(description = "检测值") @RequestParam String value,
            @Parameter(description = "分组") @RequestParam(defaultValue = "成人") String group) {
        HealthIndicatorEvaluationResult result = indicatorStandardService.evaluateValue(indicatorId, value, group);
        return Result.success(result);
    }
}

