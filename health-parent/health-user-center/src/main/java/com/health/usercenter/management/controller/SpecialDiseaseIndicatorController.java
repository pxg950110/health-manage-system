package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import com.health.usercenter.management.dto.CreateIndicatorRequest;
import com.health.usercenter.management.dto.IndicatorDTO;
import com.health.usercenter.management.entity.SpecialDiseaseIndicator;
import com.health.usercenter.management.service.SpecialDiseaseIndicatorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 专病指标监测 Controller
 */
@Tag(name = "专病指标监测", description = "专病指标监测管理接口")
@RestController
@RequestMapping("/management/special-disease")
@RequiredArgsConstructor
public class SpecialDiseaseIndicatorController {

    private final SpecialDiseaseIndicatorService indicatorService;

    @Operation(summary = "获取指标记录", description = "获取专病档案的指标监测记录")
    @GetMapping("/{id}/indicators")
    public Result<List<SpecialDiseaseIndicator>> getIndicators(
            @Parameter(description = "专病档案ID") @PathVariable Long id) {
        List<SpecialDiseaseIndicator> indicators = indicatorService.getByRecordId(id);
        return Result.success(indicators);
    }

    @Operation(summary = "分页获取指标记录", description = "分页获取专病档案的指标监测记录")
    @GetMapping("/{id}/indicators/page")
    public Result<Page<SpecialDiseaseIndicator>> getIndicatorsPage(
            @Parameter(description = "专病档案ID") @PathVariable Long id,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size) {
        Page<SpecialDiseaseIndicator> indicators = indicatorService.getByRecordId(id, page, size);
        return Result.success(indicators);
    }

    @Operation(summary = "添加指标记录", description = "为专病档案添加指标监测记录")
    @PostMapping("/{id}/indicators")
    public Result<SpecialDiseaseIndicator> createIndicator(
            @Parameter(description = "专病档案ID") @PathVariable Long id,
            @RequestBody CreateIndicatorRequest request) {
        SpecialDiseaseIndicator indicator = indicatorService.create(id, request);
        return Result.success(indicator);
    }

    @Operation(summary = "批量添加指标记录", description = "批量为专病档案添加指标监测记录")
    @PostMapping("/{id}/indicators/batch")
    public Result<List<SpecialDiseaseIndicator>> batchCreateIndicators(
            @Parameter(description = "专病档案ID") @PathVariable Long id,
            @RequestBody List<CreateIndicatorRequest> requests) {
        List<SpecialDiseaseIndicator> indicators = indicatorService.batchCreate(id, requests);
        return Result.success(indicators);
    }

    @Operation(summary = "获取指标趋势", description = "获取指定指标的趋势数据")
    @GetMapping("/{id}/indicators/trend")
    public Result<List<Map<String, Object>>> getIndicatorTrend(
            @Parameter(description = "专病档案ID") @PathVariable Long id,
            @Parameter(description = "指标编码") @RequestParam String indicatorCode,
            @Parameter(description = "开始时间") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime start,
            @Parameter(description = "结束时间") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime end) {
        // 默认查询最近30天
        if (start == null) {
            start = LocalDateTime.now().minusDays(30);
        }
        if (end == null) {
            end = LocalDateTime.now();
        }
        List<Map<String, Object>> trend = indicatorService.getIndicatorTrend(id, indicatorCode, start, end);
        return Result.success(trend);
    }

    @Operation(summary = "获取多指标趋势", description = "获取多个指标的趋势数据")
    @GetMapping("/{id}/indicators/trend/multi")
    public Result<Map<String, List<IndicatorDTO>>> getMultiIndicatorTrend(
            @Parameter(description = "专病档案ID") @PathVariable Long id,
            @Parameter(description = "指标编码(逗号分隔)") @RequestParam String indicatorCodes,
            @Parameter(description = "开始时间") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime start,
            @Parameter(description = "结束时间") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime end) {
        // 默认查询最近30天
        if (start == null) {
            start = LocalDateTime.now().minusDays(30);
        }
        if (end == null) {
            end = LocalDateTime.now();
        }
        List<String> codes = Arrays.asList(indicatorCodes.split(","));
        Map<String, List<IndicatorDTO>> trend = indicatorService.getIndicatorTrend(id, codes, start, end);
        return Result.success(trend);
    }

    @Operation(summary = "获取异常指标", description = "获取专病档案的异常指标列表")
    @GetMapping("/{id}/indicators/abnormal")
    public Result<List<SpecialDiseaseIndicator>> getAbnormalIndicators(
            @Parameter(description = "专病档案ID") @PathVariable Long id) {
        List<SpecialDiseaseIndicator> indicators = indicatorService.getAbnormalIndicators(id);
        return Result.success(indicators);
    }

    @Operation(summary = "获取最新指标", description = "获取专病档案的最新指标列表")
    @GetMapping("/{id}/indicators/latest")
    public Result<List<SpecialDiseaseIndicator>> getLatestIndicators(
            @Parameter(description = "专病档案ID") @PathVariable Long id) {
        List<SpecialDiseaseIndicator> indicators = indicatorService.getLatestIndicators(id);
        return Result.success(indicators);
    }

    @Operation(summary = "获取指标编码列表", description = "获取专病档案的所有指标编码")
    @GetMapping("/{id}/indicators/codes")
    public Result<List<String>> getIndicatorCodes(
            @Parameter(description = "专病档案ID") @PathVariable Long id) {
        List<String> codes = indicatorService.getIndicatorCodes(id);
        return Result.success(codes);
    }

    @Operation(summary = "删除指标记录", description = "删除指定的指标记录")
    @DeleteMapping("/{recordId}/indicators/{indicatorId}")
    public Result<Void> deleteIndicator(
            @Parameter(description = "专病档案ID") @PathVariable Long recordId,
            @Parameter(description = "指标记录ID") @PathVariable Long indicatorId) {
        indicatorService.delete(indicatorId);
        return Result.success();
    }
}
