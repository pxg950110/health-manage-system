package com.health.datacenter.chronicdisease.controller;

import com.health.common.context.UserContext;
import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import com.health.datacenter.chronicdisease.dto.*;
import com.health.datacenter.chronicdisease.service.ChronicDiseaseConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 专病配置管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/chronic-disease-config")
@RequiredArgsConstructor
@Tag(name = "专病配置管理", description = "基于CDR的专病配置管理接口")
@SecurityRequirement(name = "bearer-auth")
public class ChronicDiseaseConfigController {

    private final ChronicDiseaseConfigService configService;

    // ========== 配置管理 ==========

    /**
     * 获取配置列表
     */
    @GetMapping
    @Operation(summary = "获取配置列表", description = "获取专病配置列表，支持搜索和状态筛选")
    public Result<PageResult<ChronicDiseaseConfigDTO>> listConfigs(
            @Parameter(description = "搜索关键字") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态筛选") @RequestParam(required = false) String status,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int pageSize) {

        PageResult<ChronicDiseaseConfigDTO> result = configService.listConfigs(keyword, status, page, pageSize);
        return Result.success(result);
    }

    /**
     * 获取专病列表（含患者统计）
     */
    @GetMapping("/list")
    @Operation(summary = "获取专病列表", description = "获取已发布的专病列表，包含患者统计信息")
    public Result<List<DiseaseListItemDTO>> getDiseaseList() {
        List<DiseaseListItemDTO> list = configService.getDiseaseList();
        return Result.success(list);
    }

    /**
     * 获取配置详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取配置详情", description = "获取指定专病配置的详细信息")
    public Result<ChronicDiseaseConfigDTO> getConfig(
            @Parameter(description = "配置ID") @PathVariable String id) {

        ChronicDiseaseConfigDTO config = configService.getConfig(id);
        return Result.success(config);
    }

    /**
     * 通过代码获取配置
     */
    @GetMapping("/code/{code}")
    @Operation(summary = "通过代码获取配置", description = "通过专病代码获取配置")
    public Result<ChronicDiseaseConfigDTO> getConfigByCode(
            @Parameter(description = "专病代码") @PathVariable String code) {

        ChronicDiseaseConfigDTO config = configService.getConfigByCode(code);
        return Result.success(config);
    }

    /**
     * 创建配置
     */
    @PostMapping
    @Operation(summary = "创建配置", description = "创建新的专病配置")
    public Result<ChronicDiseaseConfigDTO> createConfig(
            @Valid @RequestBody CreateChronicDiseaseConfigRequest request) {

        String operator = String.valueOf(UserContext.getCurrentUserId());
        ChronicDiseaseConfigDTO config = configService.createConfig(request, operator);
        return Result.success("专病配置创建成功", config);
    }

    /**
     * 更新配置
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新配置", description = "更新指定的专病配置")
    public Result<ChronicDiseaseConfigDTO> updateConfig(
            @Parameter(description = "配置ID") @PathVariable String id,
            @Valid @RequestBody UpdateChronicDiseaseConfigRequest request) {

        String operator = String.valueOf(UserContext.getCurrentUserId());
        ChronicDiseaseConfigDTO config = configService.updateConfig(id, request, operator);
        return Result.success("专病配置更新成功", config);
    }

    /**
     * 删除配置
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除配置", description = "删除指定的专病配置（仅草稿状态可删除）")
    public Result<Void> deleteConfig(
            @Parameter(description = "配置ID") @PathVariable String id) {

        configService.deleteConfig(id);
        return Result.success("专病配置删除成功", null);
    }

    /**
     * 发布配置
     */
    @PostMapping("/{id}/publish")
    @Operation(summary = "发布配置", description = "发布专病配置")
    public Result<ChronicDiseaseConfigDTO> publishConfig(
            @Parameter(description = "配置ID") @PathVariable String id) {

        String operator = String.valueOf(UserContext.getCurrentUserId());
        ChronicDiseaseConfigDTO config = configService.publishConfig(id, operator);
        return Result.success("专病配置发布成功", config);
    }

    /**
     * 归档配置
     */
    @PostMapping("/{id}/archive")
    @Operation(summary = "归档配置", description = "归档专病配置")
    public Result<ChronicDiseaseConfigDTO> archiveConfig(
            @Parameter(description = "配置ID") @PathVariable String id) {

        String operator = String.valueOf(UserContext.getCurrentUserId());
        ChronicDiseaseConfigDTO config = configService.archiveConfig(id, operator);
        return Result.success("专病配置归档成功", config);
    }

    /**
     * 切换状态
     */
    @PostMapping("/{id}/toggle-status")
    @Operation(summary = "切换状态", description = "切换专病配置的发布/归档状态")
    public Result<ChronicDiseaseConfigDTO> toggleStatus(
            @Parameter(description = "配置ID") @PathVariable String id) {

        String operator = String.valueOf(UserContext.getCurrentUserId());
        ChronicDiseaseConfigDTO config = configService.toggleStatus(id, operator);
        return Result.success("状态切换成功", config);
    }

    /**
     * 复制配置
     */
    @PostMapping("/{id}/duplicate")
    @Operation(summary = "复制配置", description = "复制专病配置")
    public Result<ChronicDiseaseConfigDTO> duplicateConfig(
            @Parameter(description = "配置ID") @PathVariable String id,
            @Parameter(description = "新名称") @RequestParam(required = false) String newName) {

        String operator = String.valueOf(UserContext.getCurrentUserId());
        ChronicDiseaseConfigDTO config = configService.duplicateConfig(id, newName, operator);
        return Result.success("专病配置复制成功", config);
    }

    // ========== 仪表盘数据 ==========

    /**
     * 获取仪表盘数据
     */
    @GetMapping("/{diseaseId}/dashboard")
    @Operation(summary = "获取仪表盘数据", description = "获取专病仪表盘数据")
    public Result<DashboardDataDTO> getDashboardData(
            @Parameter(description = "专病ID") @PathVariable String diseaseId) {

        DashboardDataDTO data = configService.getDashboardData(diseaseId);
        return Result.success(data);
    }

    /**
     * 获取科研统计
     */
    @GetMapping("/{diseaseId}/statistics")
    @Operation(summary = "获取科研统计", description = "获取专病科研统计数据")
    public Result<ResearchSummaryDTO> getStatistics(
            @Parameter(description = "专病ID") @PathVariable String diseaseId,
            @Parameter(description = "统计周期") @RequestParam(required = false) String period) {

        ResearchSummaryDTO summary = configService.getStatistics(diseaseId, period);
        return Result.success(summary);
    }

    // ========== 验证 ==========

    /**
     * 验证代码唯一性
     */
    @GetMapping("/validate-code")
    @Operation(summary = "验证代码唯一性", description = "验证专病代码是否唯一")
    public Result<Boolean> validateCode(
            @Parameter(description = "专病代码") @RequestParam String code,
            @Parameter(description = "排除ID") @RequestParam(required = false) String excludeId) {

        boolean valid = configService.validateCode(code, excludeId);
        return Result.success(valid);
    }

    // ========== 版本管理 ==========

    /**
     * 获取版本历史
     */
    @GetMapping("/{id}/versions")
    @Operation(summary = "获取版本历史", description = "获取专病配置的版本历史")
    public Result<List<ChronicDiseaseConfigService.ConfigVersionDTO>> getVersionHistory(
            @Parameter(description = "配置ID") @PathVariable String id) {

        List<ChronicDiseaseConfigService.ConfigVersionDTO> versions = configService.getVersionHistory(id);
        return Result.success(versions);
    }

    /**
     * 回滚到指定版本
     */
    @PostMapping("/{id}/rollback")
    @Operation(summary = "回滚版本", description = "回滚专病配置到指定版本")
    public Result<ChronicDiseaseConfigDTO> rollback(
            @Parameter(description = "配置ID") @PathVariable String id,
            @Parameter(description = "目标版本") @RequestParam String version) {

        String operator = String.valueOf(UserContext.getCurrentUserId());
        ChronicDiseaseConfigDTO config = configService.rollback(id, version, operator);
        return Result.success("版本回滚成功", config);
    }

    // ========== 导入导出 ==========

    /**
     * 导出配置
     */
    @GetMapping("/{id}/export")
    @Operation(summary = "导出配置", description = "导出专病配置为JSON文件")
    public Result<String> exportConfig(
            @Parameter(description = "配置ID") @PathVariable String id) {
        // TODO: 实现导出
        return Result.success("导出功能待实现");
    }

    /**
     * 导入配置
     */
    @PostMapping("/import")
    @Operation(summary = "导入配置", description = "从JSON文件导入专病配置")
    public Result<ChronicDiseaseConfigDTO> importConfig() {
        // TODO: 实现导入
        return Result.success("导入功能待实现", null);
    }

    // ========== 预览 ==========

    /**
     * 预览配置
     */
    @PostMapping("/preview")
    @Operation(summary = "预览配置", description = "预览专病配置效果")
    public Result<DashboardDataDTO> previewConfig(
            @RequestBody CreateChronicDiseaseConfigRequest request) {
        // TODO: 实现预览
        return Result.success("预览功能待实现", null);
    }

    /**
     * 测试患者识别规则
     */
    @PostMapping("/{id}/test-identification")
    @Operation(summary = "测试识别规则", description = "测试患者识别规则")
    public Result<Object> testPatientIdentification(
            @Parameter(description = "配置ID") @PathVariable String id,
            @RequestParam(required = false) String sampleEmpi) {
        // TODO: 实现测试
        return Result.success("测试功能待实现", null);
    }
}
