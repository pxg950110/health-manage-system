package com.health.datacenter.alert.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.health.datacenter.alert.dto.AlertCreateRequest;
import com.health.datacenter.alert.dto.AlertQueryRequest;
import com.health.datacenter.alert.dto.AlertUpdateRequest;
import com.health.datacenter.alert.entity.Alert;
import com.health.datacenter.alert.service.AlertService;
import com.health.datacenter.alert.vo.AlertStatisticsVO;
import com.health.datacenter.alert.vo.AlertVO;
import com.health.datacenter.alert.vo.ApiResponse;
import com.health.datacenter.alert.vo.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预警Controller
 */
@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
@Tag(name = "预警管理", description = "健康数据预警相关接口")
public class AlertController {
    private static final Logger log = LoggerFactory.getLogger(AlertController.class);

    private final AlertService alertService;

    @PostMapping
    @Operation(summary = "创建预警", description = "手动创建健康数据预警")
    public ApiResponse<AlertVO> createAlert(@Valid @RequestBody AlertCreateRequest request) {
        Alert alert = alertService.createAlert(request);
        return ApiResponse.success(alertService.toVO(alert));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新预警", description = "更新预警信息")
    public ApiResponse<AlertVO> updateAlert(
            @Parameter(description = "预警ID") @PathVariable Long id,
            @Valid @RequestBody AlertUpdateRequest request) {
        request.setId(id);
        Alert alert = alertService.updateAlert(request);
        return ApiResponse.success(alertService.toVO(alert));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取预警详情", description = "根据ID获取预警详情")
    public ApiResponse<AlertVO> getAlert(
            @Parameter(description = "预警ID") @PathVariable Long id) {
        return ApiResponse.success(alertService.getAlertById(id));
    }

    @PostMapping("/query")
    @Operation(summary = "查询预警列表", description = "根据条件分页查询预警列表")
    public ApiResponse<PageResult<AlertVO>> queryAlerts(@RequestBody AlertQueryRequest request) {
        return ApiResponse.success(alertService.queryAlerts(request));
    }

    @GetMapping("/patient/{patientId}")
    @Operation(summary = "获取患者预警", description = "获取指定患者的所有预警")
    public ApiResponse<List<AlertVO>> getAlertsByPatient(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {
        return ApiResponse.success(alertService.getAlertsByPatientId(patientId));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新预警状态", description = "更新预警的处理状态")
    public ApiResponse<Void> updateStatus(
            @Parameter(description = "预警ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam Alert.AlertStatus status,
            @Parameter(description = "处理人ID") @RequestParam Long handledBy) {
        alertService.updateAlertStatus(id, status, handledBy);
        return ApiResponse.success("状态更新成功", null);
    }

    @PutMapping("/batch/status")
    @Operation(summary = "批量更新状态", description = "批量更新多个预警的状态")
    public ApiResponse<Void> batchUpdateStatus(
            @Parameter(description = "预警ID列表") @RequestBody List<Long> ids,
            @Parameter(description = "状态") @RequestParam Alert.AlertStatus status,
            @Parameter(description = "处理人ID") @RequestParam Long handledBy) {
        alertService.batchUpdateStatus(ids, status, handledBy);
        return ApiResponse.success("批量更新成功", null);
    }

    @GetMapping("/pending")
    @Operation(summary = "获取待处理预警", description = "获取所有待处理的预警列表")
    public ApiResponse<List<AlertVO>> getPendingAlerts() {
        return ApiResponse.success(alertService.getPendingAlerts());
    }

    @GetMapping("/critical")
    @Operation(summary = "获取紧急预警", description = "获取所有紧急且未处理的预警")
    public ApiResponse<List<AlertVO>> getCriticalAlerts() {
        return ApiResponse.success(alertService.getCriticalAlerts());
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取预警统计", description = "获取预警统计数据")
    public ApiResponse<AlertStatisticsVO> getStatistics(
            @Parameter(description = "开始时间") @RequestParam(required = false) LocalDateTime start,
            @Parameter(description = "结束时间") @RequestParam(required = false) LocalDateTime end) {
        if (start == null) {
            start = LocalDateTime.now().minusDays(7);
        }
        if (end == null) {
            end = LocalDateTime.now();
        }
        return ApiResponse.success(alertService.getAlertStatistics(start, end));
    }
}
