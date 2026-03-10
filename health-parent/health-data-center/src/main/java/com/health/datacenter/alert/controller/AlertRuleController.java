package com.health.datacenter.alert.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.health.datacenter.alert.dto.AlertRuleCreateRequest;
import com.health.datacenter.alert.entity.Alert;
import com.health.datacenter.alert.entity.AlertRuleEntity;
import com.health.datacenter.alert.service.AlertRuleService;
import com.health.datacenter.alert.vo.AlertRuleVO;
import com.health.datacenter.alert.vo.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预警规则Controller
 */
@RestController
@RequestMapping("/api/rules")
@RequiredArgsConstructor
@Tag(name = "预警规则管理", description = "健康预警规则相关接口")
public class AlertRuleController {
    private static final Logger log = LoggerFactory.getLogger(AlertRuleController.class);

    private final AlertRuleService ruleService;

    @PostMapping
    @Operation(summary = "创建规则", description = "创建新的预警规则")
    public ApiResponse<AlertRuleVO> createRule(@Valid @RequestBody AlertRuleCreateRequest request) {
        AlertRuleEntity rule = ruleService.createRule(request);
        return ApiResponse.success(ruleService.toVO(rule));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新规则", description = "更新预警规则")
    public ApiResponse<AlertRuleVO> updateRule(
            @Parameter(description = "规则ID") @PathVariable Long id,
            @Valid @RequestBody AlertRuleCreateRequest request) {
        AlertRuleEntity rule = ruleService.updateRule(id, request);
        return ApiResponse.success(ruleService.toVO(rule));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取规则详情", description = "根据ID获取规则详情")
    public ApiResponse<AlertRuleVO> getRule(
            @Parameter(description = "规则ID") @PathVariable Long id) {
        return ApiResponse.success(ruleService.getRuleById(id));
    }

    @GetMapping
    @Operation(summary = "查询规则列表", description = "分页查询预警规则")
    public ApiResponse<Page<AlertRuleVO>> queryRules(
            @Parameter(description = "关键字") @RequestParam(required = false) String keyword,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("priority").descending());
        return ApiResponse.success(ruleService.queryRules(keyword, pageable));
    }

    @GetMapping("/active")
    @Operation(summary = "获取启用规则", description = "获取所有启用的预警规则")
    public ApiResponse<List<AlertRuleEntity>> getActiveRules() {
        return ApiResponse.success(ruleService.getActiveRules());
    }

    @GetMapping("/type/{alertType}")
    @Operation(summary = "按类型获取规则", description = "根据预警类型获取启用的规则")
    public ApiResponse<List<AlertRuleEntity>> getRulesByType(
            @Parameter(description = "预警类型") @PathVariable Alert.AlertType alertType) {
        return ApiResponse.success(ruleService.getActiveRulesByType(alertType));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除规则", description = "删除预警规则")
    public ApiResponse<Void> deleteRule(
            @Parameter(description = "规则ID") @PathVariable Long id) {
        ruleService.deleteRule(id);
        return ApiResponse.success("删除成功", null);
    }

    @PutMapping("/{id}/toggle")
    @Operation(summary = "切换规则状态", description = "启用或禁用预警规则")
    public ApiResponse<Void> toggleStatus(
            @Parameter(description = "规则ID") @PathVariable Long id,
            @Parameter(description = "是否启用") @RequestParam Boolean isActive) {
        ruleService.toggleRuleStatus(id, isActive);
        return ApiResponse.success("状态更新成功", null);
    }
}
