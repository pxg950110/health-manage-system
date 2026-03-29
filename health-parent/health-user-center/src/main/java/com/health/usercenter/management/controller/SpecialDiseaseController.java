package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import com.health.usercenter.management.dto.CreateSpecialDiseaseRequest;
import com.health.usercenter.management.dto.UpdateSpecialDiseaseRequest;
import com.health.usercenter.management.entity.SpecialDiseaseRecord;
import com.health.usercenter.management.service.SpecialDiseaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 专病档案管理 Controller
 */
@Tag(name = "专病档案管理", description = "专病档案管理接口")
@RestController
@RequestMapping("/management/special-disease")
@RequiredArgsConstructor
public class SpecialDiseaseController {

    private final SpecialDiseaseService specialDiseaseService;

    @Operation(summary = "创建专病档案", description = "为患者创建专病档案")
    @PostMapping
    public Result<SpecialDiseaseRecord> create(@RequestBody CreateSpecialDiseaseRequest request) {
        SpecialDiseaseRecord created = specialDiseaseService.create(request);
        return Result.success(created);
    }

    @Operation(summary = "获取专病档案详情", description = "根据ID获取专病档案详情")
    @GetMapping("/{id}")
    public Result<SpecialDiseaseRecord> getById(
            @Parameter(description = "档案ID") @PathVariable Long id) {
        SpecialDiseaseRecord record = specialDiseaseService.getById(id);
        return Result.success(record);
    }

    @Operation(summary = "更新专病档案", description = "更新专病档案信息")
    @PutMapping("/{id}")
    public Result<SpecialDiseaseRecord> update(
            @Parameter(description = "档案ID") @PathVariable Long id,
            @RequestBody UpdateSpecialDiseaseRequest request) {
        SpecialDiseaseRecord updated = specialDiseaseService.update(id, request);
        return Result.success(updated);
    }

    @Operation(summary = "删除专病档案", description = "删除指定的专病档案")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "档案ID") @PathVariable Long id) {
        specialDiseaseService.delete(id);
        return Result.success();
    }

    @Operation(summary = "获取患者专病列表", description = "获取指定患者的所有专病档案")
    @GetMapping("/patient/{patientId}")
    public Result<List<SpecialDiseaseRecord>> getByPatientId(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {
        List<SpecialDiseaseRecord> records = specialDiseaseService.getByPatientId(patientId);
        return Result.success(records);
    }

    @Operation(summary = "分页查询专病档案", description = "支持多条件分页查询")
    @GetMapping("/search")
    public Result<Page<SpecialDiseaseRecord>> search(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "患者ID") @RequestParam(required = false) Long patientId,
            @Parameter(description = "患者姓名") @RequestParam(required = false) String patientName,
            @Parameter(description = "专病类型ID") @RequestParam(required = false) Long diseaseTypeId,
            @Parameter(description = "专病名称") @RequestParam(required = false) String diseaseName,
            @Parameter(description = "状态") @RequestParam(required = false) String status,
            @Parameter(description = "严重程度") @RequestParam(required = false) String severity,
            @Parameter(description = "风险等级") @RequestParam(required = false) String riskLevel,
            @Parameter(description = "是否有待随访") @RequestParam(required = false) Boolean hasFollowUpDue,
            @Parameter(description = "专病编码") @RequestParam(required = false) String diseaseCode) {
        Page<SpecialDiseaseRecord> result = specialDiseaseService.search(
            page, size, patientId, patientName, diseaseTypeId, diseaseName, status, severity, riskLevel, hasFollowUpDue, diseaseCode);
        return Result.success(result);
    }

    @Operation(summary = "更新专病档案状态", description = "更新专病档案状态")
    @PatchMapping("/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "档案ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam String status) {
        specialDiseaseService.updateStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "更新随访计划", description = "更新专病的随访计划")
    @PatchMapping("/{id}/follow-up-plan")
    public Result<Void> updateFollowUpPlan(
            @Parameter(description = "档案ID") @PathVariable Long id,
            @Parameter(description = "下次随访日期") @RequestParam(required = false) LocalDate nextFollowUp,
            @Parameter(description = "随访频率（天）") @RequestParam(required = false) Integer followUpFrequency) {
        specialDiseaseService.updateFollowUpPlan(id, nextFollowUp, followUpFrequency);
        return Result.success();
    }

    @Operation(summary = "获取待随访列表", description = "获取需要随访的专病患者列表")
    @GetMapping("/follow-up/pending")
    public Result<List<SpecialDiseaseRecord>> getPendingFollowUps(
            @RequestParam(defaultValue = "7") int days) {
        List<SpecialDiseaseRecord> records = specialDiseaseService.getPendingFollowUps(days);
        return Result.success(records);
    }

    @Operation(summary = "获取专病统计数据", description = "获取专病管理统计数据")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = specialDiseaseService.getStatistics();
        return Result.success(stats);
    }

    @Operation(summary = "获取专病类型统计", description = "获取各专病类型的患者数量统计")
    @GetMapping("/statistics/by-type")
    public Result<List<Map<String, Object>>> getDiseaseTypeStatistics() {
        List<Map<String, Object>> stats = specialDiseaseService.getDiseaseTypeStatistics();
        return Result.success(stats);
    }
}
