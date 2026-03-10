package com.health.datacenter.data.controller;

import com.health.common.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.health.datacenter.data.dto.AlertRuleDTO;
import com.health.datacenter.data.dto.AlertPreferenceDTO;
import com.health.datacenter.data.dto.AnomalyAlertDTO;
import com.health.datacenter.data.service.AnomalyDetectionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 健康异常告警控制器
 */
@Slf4j
@RestController
@RequestMapping("/health-alerts")
@RequiredArgsConstructor
@Tag(name = "健康异常告警接口", description = "健康数据异常检测和告警相关接口")
public class HealthAlertController {

    private final AnomalyDetectionService anomalyDetectionService;

    /**
     * 获取用户的告警列表
     */
    @GetMapping
    @Operation(summary = "获取告警列表", description = "获取用户的健康异常告警列表")
    public Result<List<AnomalyAlertDTO>> getUserAlerts(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "页大小") @RequestParam(defaultValue = "10") Integer size) {

        List<AnomalyAlertDTO> alerts = anomalyDetectionService.getUserAlerts(current, size);
        return Result.success("获取告警列表成功", alerts);
    }

    /**
     * 手动检测异常
     */
    @PostMapping("/detect/{recordId}")
    @Operation(summary = "手动检测异常", description = "手动触发对指定健康记录的异常检测")
    public Result<Void> manualDetect(@Parameter(description = "健康记录ID") @PathVariable Long recordId) {
        anomalyDetectionService.detectAnomaliesByRecordId(recordId);
        return Result.success("异常检测完成", null);
    }

    /**
     * 标记告警为已读
     */
    @PutMapping("/alerts/{alertId}/read")
    @Operation(summary = "标记告警已读", description = "标记告警为已读状态")
    public Result<Void> markAsRead(@Parameter(description = "告警ID") @PathVariable Long alertId) {
        anomalyDetectionService.markAlertAsRead(alertId);
        return Result.success("标记成功", null);
    }

    /**
     * 标记告警为已解决
     */
    @PutMapping("/alerts/{alertId}/resolve")
    @Operation(summary = "解决告警", description = "标记告警为已解决状态")
    public Result<Void> resolveAlert(@Parameter(description = "告警ID") @PathVariable Long alertId) {
        anomalyDetectionService.markAlertAsResolved(alertId);
        return Result.success("解决成功", null);
    }

    /**
     * 创建告警规则
     */
    @PostMapping("/rules")
    @Operation(summary = "创建告警规则", description = "创建自定义的异常检测规则")
    public Result<Void> createAlertRule(@Valid @RequestBody AlertRuleDTO request) {
        anomalyDetectionService.createAlertRule(request);
        return Result.success("规则创建成功", null);
    }

    /**
     * 更新告警规则
     */
    @PutMapping("/rules/{ruleId}")
    @Operation(summary = "更新告警规则", description = "更新指定的异常检测规则")
    public Result<Void> updateAlertRule(
            @Parameter(description = "规则ID") @PathVariable Long ruleId,
            @Valid @RequestBody AlertRuleDTO request) {

        anomalyDetectionService.updateAlertRule(ruleId, request);
        return Result.success("规则更新成功", null);
    }

    /**
     * 删除告警规则
     */
    @DeleteMapping("/rules/{ruleId}")
    @Operation(summary = "删除告警规则", description = "删除指定的异常检测规则")
    public Result<Void> deleteAlertRule(@Parameter(description = "规则ID") @PathVariable Long ruleId) {
        anomalyDetectionService.deleteAlertRule(ruleId);
        return Result.success("规则删除成功", null);
    }

    /**
     * 获取用户的告警规则
     */
    @GetMapping("/rules")
    @Operation(summary = "获取告警规则", description = "获取用户自定义的异常检测规则")
    public Result<List<AlertRuleDTO>> getUserAlertRules() {
        List<AlertRuleDTO> rules = anomalyDetectionService.getUserAlertRules();
        return Result.success("获取规则成功", rules);
    }

    /**
     * 设置告警偏好
     */
    @PostMapping("/preferences")
    @Operation(summary = "设置告警偏好", description = "设置用户接收告警通知的偏好")
    public Result<Void> setAlertPreferences(@Valid @RequestBody AlertPreferenceDTO request) {
        anomalyDetectionService.setAlertPreferences(request);
        return Result.success("偏好设置成功", null);
    }

    /**
     * 获取告警偏好
     */
    @GetMapping("/preferences")
    @Operation(summary = "获取告警偏好", description = "获取用户当前的告警通知偏好")
    public Result<AlertPreferenceDTO> getAlertPreferences() {
        AlertPreferenceDTO preference = anomalyDetectionService.getAlertPreferences();
        return Result.success("获取偏好成功", preference);
    }
}

