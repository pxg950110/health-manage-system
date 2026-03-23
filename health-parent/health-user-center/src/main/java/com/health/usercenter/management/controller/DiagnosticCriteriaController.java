package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import com.health.usercenter.management.dto.specialdisease.CreateDiagnosticCriteriaRequest;
import com.health.usercenter.management.dto.specialdisease.EvaluationRequest;
import com.health.usercenter.management.dto.specialdisease.EvaluationResultDTO;
import com.health.usercenter.management.dto.specialdisease.UpdateDiagnosticCriteriaRequest;
import com.health.usercenter.management.entity.DiagnosticCriteria;
import com.health.usercenter.management.service.DiagnosticCriteriaService;
import com.health.usercenter.management.service.DiagnosticEvaluationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 诊断标准管理 Controller
 */
@Tag(name = "诊断标准管理", description = "诊断标准配置管理接口")
@RestController
@RequestMapping("/management/special-disease/criteria")
@RequiredArgsConstructor
public class DiagnosticCriteriaController {

    private final DiagnosticCriteriaService diagnosticCriteriaService;
    private final DiagnosticEvaluationService diagnosticEvaluationService;

    @Operation(summary = "获取诊断标准列表", description = "获取所有诊断标准或根据专病类型ID筛选")
    @GetMapping
    public Result<List<DiagnosticCriteria>> getList(
            @Parameter(description = "专病类型ID") @RequestParam(required = false) Long diseaseTypeId) {
        List<DiagnosticCriteria> list = diseaseTypeId != null ?
            diagnosticCriteriaService.getByDiseaseTypeId(diseaseTypeId) :
            diagnosticCriteriaService.getAll();
        return Result.success(list);
    }

    @Operation(summary = "获取诊断标准详情", description = "根据ID获取诊断标准详情")
    @GetMapping("/{id}")
    public Result<DiagnosticCriteria> getById(
            @Parameter(description = "诊断标准ID") @PathVariable Long id) {
        DiagnosticCriteria criteria = diagnosticCriteriaService.getById(id);
        return Result.success(criteria);
    }

    @Operation(summary = "创建诊断标准", description = "创建新的诊断标准配置")
    @PostMapping
    public Result<DiagnosticCriteria> create(
            @Valid @RequestBody CreateDiagnosticCriteriaRequest request) {
        DiagnosticCriteria created = diagnosticCriteriaService.create(request);
        return Result.success(created);
    }

    @Operation(summary = "更新诊断标准", description = "更新诊断标准配置信息")
    @PutMapping("/{id}")
    public Result<DiagnosticCriteria> update(
            @Parameter(description = "诊断标准ID") @PathVariable Long id,
            @Valid @RequestBody UpdateDiagnosticCriteriaRequest request) {
        DiagnosticCriteria updated = diagnosticCriteriaService.update(id, request);
        return Result.success(updated);
    }

    @Operation(summary = "删除诊断标准", description = "删除指定的诊断标准配置")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "诊断标准ID") @PathVariable Long id) {
        diagnosticCriteriaService.delete(id);
        return Result.success();
    }

    @Operation(summary = "分页查询诊断标准", description = "支持多条件分页查询")
    @GetMapping("/search")
    public Result<Page<DiagnosticCriteria>> search(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "专病类型ID") @RequestParam(required = false) Long diseaseTypeId,
            @Parameter(description = "标准类型") @RequestParam(required = false) String criteriaType,
            @Parameter(description = "状态") @RequestParam(required = false) String status) {
        Page<DiagnosticCriteria> result = diagnosticCriteriaService.search(page, size, diseaseTypeId, criteriaType, status);
        return Result.success(result);
    }

    @Operation(summary = "根据标准类型获取诊断标准", description = "获取指定专病类型和标准类型的诊断标准")
    @GetMapping("/by-type")
    public Result<List<DiagnosticCriteria>> getByType(
            @Parameter(description = "专病类型ID") @RequestParam Long diseaseTypeId,
            @Parameter(description = "标准类型(inclusion/exclusion/screening)") @RequestParam String criteriaType) {
        List<DiagnosticCriteria> list = diagnosticCriteriaService.getByDiseaseTypeIdAndCriteriaType(diseaseTypeId, criteriaType);
        return Result.success(list);
    }

    @Operation(summary = "获取必须诊断标准", description = "获取指定专病类型的必须满足的诊断标准")
    @GetMapping("/required")
    public Result<List<DiagnosticCriteria>> getRequiredCriteria(
            @Parameter(description = "专病类型ID") @RequestParam Long diseaseTypeId) {
        List<DiagnosticCriteria> list = diagnosticCriteriaService.getRequiredCriteria(diseaseTypeId);
        return Result.success(list);
    }

    @Operation(summary = "更新诊断标准状态", description = "更新诊断标准状态(active/inactive)")
    @PatchMapping("/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "诊断标准ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam String status) {
        diagnosticCriteriaService.updateStatus(id, status);
        return Result.success();
    }

    // ============= 评估接口 =============

    @Operation(summary = "评估患者是否符合诊断标准", description = "根据诊断标准评估患者是否符合专病入组条件")
    @PostMapping("/evaluate")
    public Result<EvaluationResultDTO> evaluatePatient(
            @Valid @RequestBody EvaluationRequest request) {
        EvaluationResultDTO result = diagnosticEvaluationService.evaluate(request);
        return Result.success(result);
    }

    @Operation(summary = "批量评估患者", description = "批量评估多个患者是否符合诊断标准")
    @PostMapping("/evaluate/batch")
    public Result<List<EvaluationResultDTO>> batchEvaluate(
            @Parameter(description = "患者ID列表") @RequestBody List<Long> patientIds,
            @Parameter(description = "专病类型ID") @RequestParam Long diseaseTypeId) {
        List<EvaluationResultDTO> results = diagnosticEvaluationService.batchEvaluate(patientIds, diseaseTypeId);
        return Result.success(results);
    }
}
