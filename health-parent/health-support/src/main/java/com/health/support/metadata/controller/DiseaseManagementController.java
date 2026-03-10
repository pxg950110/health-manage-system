package com.health.support.metadata.controller;

import com.health.support.metadata.common.Result;
import com.health.support.metadata.entity.DiseaseDefinition;
import com.health.support.metadata.entity.DiseasePatient;
import com.health.support.metadata.entity.IndicatorDefinition;
import com.health.support.metadata.service.DiseaseManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 专病管理 Controller
 */
@Tag(name = "专病管理", description = "专病管理相关接口")
@RestController
@RequestMapping("/api/disease")
@RequiredArgsConstructor
public class DiseaseManagementController {

    private final DiseaseManagementService diseaseManagementService;

    // ============================================================================
    // 专病定义相关接口
    // ============================================================================

    /**
     * 创建专病定义
     */
    @Operation(summary = "创建专病定义")
    @PostMapping("/definitions")
    public Result<DiseaseDefinition> createDiseaseDefinition(@Valid @RequestBody DiseaseDefinition definition) {
        DiseaseDefinition created = diseaseManagementService.createDiseaseDefinition(definition);
        return Result.success("创建成功", created);
    }

    /**
     * 更新专病定义
     */
    @Operation(summary = "更新专病定义")
    @PutMapping("/definitions/{id}")
    public Result<DiseaseDefinition> updateDiseaseDefinition(
            @Parameter(description = "专病ID") @PathVariable Long id,
            @Valid @RequestBody DiseaseDefinition definition) {
        DiseaseDefinition updated = diseaseManagementService.updateDiseaseDefinition(id, definition);
        return Result.success("更新成功", updated);
    }

    /**
     * 获取专病定义详情
     */
    @Operation(summary = "获取专病定义详情")
    @GetMapping("/definitions/{id}")
    public Result<DiseaseDefinition> getDiseaseDefinition(
            @Parameter(description = "专病ID") @PathVariable Long id) {
        DiseaseDefinition definition = diseaseManagementService.getDiseaseDefinition(id);
        return Result.success(definition);
    }

    /**
     * 根据编码获取专病定义
     */
    @Operation(summary = "根据编码获取专病定义")
    @GetMapping("/definitions/code/{code}")
    public Result<DiseaseDefinition> getDiseaseDefinitionByCode(
            @Parameter(description = "专病编码") @PathVariable String code) {
        DiseaseDefinition definition = diseaseManagementService.getDiseaseDefinitionByCode(code);
        return Result.success(definition);
    }

    /**
     * 获取所有活跃专病定义
     */
    @Operation(summary = "获取所有活跃专病定义")
    @GetMapping("/definitions")
    public Result<List<DiseaseDefinition>> getActiveDiseaseDefinitions() {
        List<DiseaseDefinition> definitions = diseaseManagementService.getActiveDiseaseDefinitions();
        return Result.success(definitions);
    }

    /**
     * 根据分类获取专病定义
     */
    @Operation(summary = "根据分类获取专病定义")
    @GetMapping("/definitions/category/{category}")
    public Result<List<DiseaseDefinition>> getDiseaseDefinitionsByCategory(
            @Parameter(description = "分类") @PathVariable String category) {
        List<DiseaseDefinition> definitions = diseaseManagementService.getDiseaseDefinitionsByCategory(category);
        return Result.success(definitions);
    }

    /**
     * 搜索专病定义
     */
    @Operation(summary = "搜索专病定义")
    @GetMapping("/definitions/search")
    public Result<List<DiseaseDefinition>> searchDiseaseDefinitions(
            @Parameter(description = "关键词") @RequestParam String keyword) {
        List<DiseaseDefinition> definitions = diseaseManagementService.searchDiseaseDefinitions(keyword);
        return Result.success(definitions);
    }

    /**
     * 删除专病定义
     */
    @Operation(summary = "删除专病定义")
    @DeleteMapping("/definitions/{id}")
    public Result<Void> deleteDiseaseDefinition(
            @Parameter(description = "专病ID") @PathVariable Long id) {
        diseaseManagementService.deleteDiseaseDefinition(id);
        return Result.success();
    }

    // ============================================================================
    // 专病患者相关接口
    // ============================================================================

    /**
     * 患者入组
     */
    @Operation(summary = "患者入组")
    @PostMapping("/patients/enroll")
    public Result<DiseasePatient> enrollPatient(
            @RequestParam String empi,
            @RequestParam Long diseaseId,
            @RequestParam(required = false) String stage,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String riskLevel) {
        DiseasePatient patient = diseaseManagementService.enrollPatient(empi, diseaseId, stage, severity, riskLevel);
        return Result.success("入组成功", patient);
    }

    /**
     * 获取专病患者列表
     */
    @Operation(summary = "获取专病患者列表")
    @GetMapping("/{diseaseId}/patients")
    public Result<List<DiseasePatient>> getDiseasePatients(
            @Parameter(description = "专病ID") @PathVariable Long diseaseId) {
        List<DiseasePatient> patients = diseaseManagementService.getDiseasePatients(diseaseId);
        return Result.success(patients);
    }

    /**
     * 获取患者的专病列表
     */
    @Operation(summary = "获取患者的专病列表")
    @GetMapping("/patients/{empi}")
    public Result<List<DiseasePatient>> getPatientDiseases(
            @Parameter(description = "EMPI号") @PathVariable String empi) {
        List<DiseasePatient> diseases = diseaseManagementService.getPatientDiseases(empi);
        return Result.success(diseases);
    }

    /**
     * 根据风险等级获取患者
     */
    @Operation(summary = "根据风险等级获取患者")
    @GetMapping("/{diseaseId}/patients/risk/{riskLevel}")
    public Result<List<DiseasePatient>> getPatientsByRiskLevel(
            @Parameter(description = "专病ID") @PathVariable Long diseaseId,
            @Parameter(description = "风险等级") @PathVariable String riskLevel) {
        List<DiseasePatient> patients = diseaseManagementService.getPatientsByRiskLevel(diseaseId, riskLevel);
        return Result.success(patients);
    }

    /**
     * 更新患者状态
     */
    @Operation(summary = "更新患者状态")
    @PutMapping("/patients/{id}/status")
    public Result<DiseasePatient> updatePatientStatus(
            @Parameter(description = "患者记录ID") @PathVariable Long id,
            @RequestParam String status) {
        DiseasePatient patient = diseaseManagementService.updatePatientStatus(id, status);
        return Result.success("更新成功", patient);
    }

    /**
     * 获取专病统计信息
     */
    @Operation(summary = "获取专病统计信息")
    @GetMapping("/{diseaseId}/statistics")
    public Result<Map<String, Object>> getDiseaseStatistics(
            @Parameter(description = "专病ID") @PathVariable Long diseaseId) {
        Map<String, Object> stats = diseaseManagementService.getDiseaseStatistics(diseaseId);
        return Result.success(stats);
    }

    /**
     * 获取所有专病统计信息
     */
    @Operation(summary = "获取所有专病统计信息")
    @GetMapping("/statistics/all")
    public Result<Map<String, Long>> getAllDiseaseStatistics() {
        Map<String, Long> stats = diseaseManagementService.getAllDiseaseStatistics();
        return Result.success(stats);
    }

    // ============================================================================
    // 指标定义相关接口
    // ============================================================================

    /**
     * 创建指标定义
     */
    @Operation(summary = "创建指标定义")
    @PostMapping("/indicators")
    public Result<IndicatorDefinition> createIndicatorDefinition(@Valid @RequestBody IndicatorDefinition indicator) {
        IndicatorDefinition created = diseaseManagementService.createIndicatorDefinition(indicator);
        return Result.success("创建成功", created);
    }

    /**
     * 根据专病ID获取指标列表
     */
    @Operation(summary = "根据专病ID获取指标列表")
    @GetMapping("/{diseaseId}/indicators")
    public Result<List<IndicatorDefinition>> getIndicatorsByDisease(
            @Parameter(description = "专病ID") @PathVariable Long diseaseId) {
        List<IndicatorDefinition> indicators = diseaseManagementService.getIndicatorsByDisease(diseaseId);
        return Result.success(indicators);
    }

    /**
     * 根据指标类型获取指标列表
     */
    @Operation(summary = "根据指标类型获取指标列表")
    @GetMapping("/indicators/type/{type}")
    public Result<List<IndicatorDefinition>> getIndicatorsByType(
            @Parameter(description = "指标类型") @PathVariable String type) {
        List<IndicatorDefinition> indicators = diseaseManagementService.getIndicatorsByType(type);
        return Result.success(indicators);
    }

    /**
     * 根据专病ID和指标类型获取指标列表
     */
    @Operation(summary = "根据专病ID和指标类型获取指标列表")
    @GetMapping("/{diseaseId}/indicators/type/{type}")
    public Result<List<IndicatorDefinition>> getIndicatorsByDiseaseAndType(
            @Parameter(description = "专病ID") @PathVariable Long diseaseId,
            @Parameter(description = "指标类型") @PathVariable String type) {
        List<IndicatorDefinition> indicators = diseaseManagementService.getIndicatorsByDiseaseAndType(diseaseId, type);
        return Result.success(indicators);
    }

    /**
     * 更新指标定义
     */
    @Operation(summary = "更新指标定义")
    @PutMapping("/indicators/{id}")
    public Result<IndicatorDefinition> updateIndicatorDefinition(
            @Parameter(description = "指标ID") @PathVariable Long id,
            @Valid @RequestBody IndicatorDefinition indicator) {
        IndicatorDefinition updated = diseaseManagementService.updateIndicatorDefinition(id, indicator);
        return Result.success("更新成功", updated);
    }

    /**
     * 删除指标定义
     */
    @Operation(summary = "删除指标定义")
    @DeleteMapping("/indicators/{id}")
    public Result<Void> deleteIndicatorDefinition(
            @Parameter(description = "指标ID") @PathVariable Long id) {
        diseaseManagementService.deleteIndicatorDefinition(id);
        return Result.success();
    }
}
