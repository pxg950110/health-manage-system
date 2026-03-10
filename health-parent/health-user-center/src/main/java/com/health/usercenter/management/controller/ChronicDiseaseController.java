package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import com.health.usercenter.management.entity.ChronicDiseaseRecord;
import com.health.usercenter.management.entity.DiseaseType;
import com.health.usercenter.management.entity.FollowUpRecord;
import com.health.usercenter.management.service.ChronicDiseaseService;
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
 * 慢病管理 Controller (MVC模式)
 * 
 * 职责：接收请求、参数校验、调用Service、返回响应
 */
@Tag(name = "慢病管理", description = "慢性疾病管理接口")
@RestController
@RequestMapping("/management/chronic")
@RequiredArgsConstructor
public class ChronicDiseaseController {

    private final ChronicDiseaseService chronicDiseaseService;

    // ==================== 慢病档案管理 ====================

    @Operation(summary = "创建慢病档案", description = "为患者创建慢性疾病档案")
    @PostMapping
    public Result<ChronicDiseaseRecord> create(@RequestBody ChronicDiseaseRecord record) {
        ChronicDiseaseRecord created = chronicDiseaseService.create(record);
        return Result.success(created);
    }

    @Operation(summary = "获取慢病档案详情", description = "根据ID获取慢病档案详情")
    @GetMapping("/{id}")
    public Result<ChronicDiseaseRecord> getById(@PathVariable Long id) {
        ChronicDiseaseRecord record = chronicDiseaseService.getById(id);
        return Result.success(record);
    }

    @Operation(summary = "获取患者的慢病档案列表", description = "获取指定患者的所有慢病档案")
    @GetMapping("/patient/{patientId}")
    public Result<List<ChronicDiseaseRecord>> getByPatientId(@PathVariable Long patientId) {
        List<ChronicDiseaseRecord> records = chronicDiseaseService.getByPatientId(patientId);
        return Result.success(records);
    }

    @Operation(summary = "更新慢病档案", description = "更新慢病档案信息")
    @PutMapping("/{id}")
    public Result<ChronicDiseaseRecord> update(
            @PathVariable Long id,
            @RequestBody ChronicDiseaseRecord record) {
        ChronicDiseaseRecord updated = chronicDiseaseService.update(id, record);
        return Result.success(updated);
    }

    @Operation(summary = "删除慢病记录", description = "删除指定的慢病档案")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        chronicDiseaseService.delete(id);
        return Result.success();
    }

    @Operation(summary = "更新慢病状态", description = "更新慢病档案状态")
    @PatchMapping("/{id}/status")
    public Result<Void> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        chronicDiseaseService.updateStatus(id, status);
        return Result.success();
    }

    // ==================== 分页查询 ====================

    @Operation(summary = "分页查询慢病列表", description = "支持多条件分页查询")
    @GetMapping("/search")
    public Result<Page<ChronicDiseaseRecord>> search(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "患者ID") @RequestParam(required = false) Long patientId,
            @Parameter(description = "患者姓名") @RequestParam(required = false) String patientName,
            @Parameter(description = "疾病名称") @RequestParam(required = false) String diseaseName,
            @Parameter(description = "疾病分类") @RequestParam(required = false) String diseaseCategory,
            @Parameter(description = "状态") @RequestParam(required = false) String status,
            @Parameter(description = "严重程度") @RequestParam(required = false) String severity,
            @Parameter(description = "是否有待随访") @RequestParam(required = false) Boolean hasFollowUpDue) {

        Page<ChronicDiseaseRecord> result = chronicDiseaseService.search(
            page, size, patientId, patientName, diseaseName, diseaseCategory, status, severity, hasFollowUpDue);
        return Result.success(result);
    }

    // ==================== 随访计划 ====================

    @Operation(summary = "更新随访计划", description = "更新慢病的随访计划")
    @PatchMapping("/{id}/follow-up-plan")
    public Result<Void> updateFollowUpPlan(
            @PathVariable Long id,
            @Parameter(description = "下次随访日期") @RequestParam(required = false) LocalDate nextFollowUp,
            @Parameter(description = "随访频率（天）") @RequestParam(required = false) Integer followUpFrequency) {
        chronicDiseaseService.updateFollowUpPlan(id, nextFollowUp, followUpFrequency);
        return Result.success();
    }

    @Operation(summary = "获取待随访列表", description = "获取需要随访的慢病患者列表")
    @GetMapping("/follow-up/pending")
    public Result<List<ChronicDiseaseRecord>> getPendingFollowUps(
            @RequestParam(defaultValue = "7") int days) {
        List<ChronicDiseaseRecord> records = chronicDiseaseService.getPendingFollowUps(days);
        return Result.success(records);
    }

    // ==================== 随访记录 ====================

    @Operation(summary = "创建随访记录", description = "创建慢病随访记录")
    @PostMapping("/{chronicId}/follow-ups")
    public Result<FollowUpRecord> createFollowUp(
            @PathVariable Long chronicId,
            @RequestBody FollowUpRecord followUp) {
        FollowUpRecord created = chronicDiseaseService.createFollowUp(chronicId, followUp);
        return Result.success(created);
    }

    @Operation(summary = "获取随访记录列表", description = "获取慢病档案的随访记录")
    @GetMapping("/{chronicId}/follow-ups")
    public Result<List<FollowUpRecord>> getFollowUps(@PathVariable Long chronicId) {
        List<FollowUpRecord> records = chronicDiseaseService.getFollowUps(chronicId);
        return Result.success(records);
    }

    @Operation(summary = "获取患者的随访记录", description = "获取患者的所有随访记录")
    @GetMapping("/patient/{patientId}/follow-ups")
    public Result<List<FollowUpRecord>> getPatientFollowUps(@PathVariable Long patientId) {
        List<FollowUpRecord> records = chronicDiseaseService.getPatientFollowUps(patientId);
        return Result.success(records);
    }

    // ==================== 统计与字典 ====================

    @Operation(summary = "慢病统计", description = "获取慢病管理统计数据")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = chronicDiseaseService.getStatistics();
        return Result.success(stats);
    }

    @Operation(summary = "获取疾病类型列表", description = "获取所有可用的疾病类型")
    @GetMapping("/disease-types")
    public Result<List<DiseaseType>> getDiseaseTypes(
            @Parameter(description = "疾病分类") @RequestParam(required = false) String category) {
        List<DiseaseType> types = chronicDiseaseService.getDiseaseTypes(category);
        return Result.success(types);
    }

    @Operation(summary = "获取慢病分类列表", description = "获取所有疾病分类")
    @GetMapping("/categories")
    public Result<List<String>> getCategories() {
        List<String> categories = chronicDiseaseService.getCategories();
        return Result.success(categories);
    }
}

