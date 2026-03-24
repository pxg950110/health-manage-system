package com.health.usercenter.management.controller;

import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import com.health.usercenter.management.dto.VitalSignRecordDTO;
import com.health.usercenter.management.service.VitalSignRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 生命体征管理Controller
 */
@Tag(name = "生命体征管理", description = "生命体征记录、趋势分析、预警管理接口")
@RestController
@RequestMapping("/management/vital-signs")
@RequiredArgsConstructor
public class VitalSignController {

    private final VitalSignRecordService vitalSignService;

    @Operation(summary = "获取患者生命体征记录列表", description = "分页获取指定患者的生命体征记录")
    @GetMapping("/patients/{patientId}")
    public PageResult<VitalSignRecordDTO> list(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by("recordDate").descending());
        Page<VitalSignRecordDTO> result = vitalSignService.getByPatientId(patientId, pageable);
        return PageResult.success(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "获取最新记录", description = "获取患者最新的生命体征记录")
    @GetMapping("/patients/{patientId}/latest")
    public Result<VitalSignRecordDTO> getLatest(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {

        VitalSignRecordDTO record = vitalSignService.getLatestByPatientId(patientId);
        return Result.success(record);
    }

    @Operation(summary = "获取记录详情", description = "根据ID获取生命体征记录详情")
    @GetMapping("/{id}")
    public Result<VitalSignRecordDTO> getById(
            @Parameter(description = "记录ID") @PathVariable Long id) {

        VitalSignRecordDTO record = vitalSignService.getById(id);
        return Result.success(record);
    }

    @Operation(summary = "创建记录", description = "创建新的生命体征记录")
    @PostMapping("/patients/{patientId}")
    public Result<VitalSignRecordDTO> create(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Valid @RequestBody VitalSignRecordDTO dto) {

        VitalSignRecordDTO created = vitalSignService.create(patientId, dto);
        return Result.success(created);
    }

    @Operation(summary = "更新记录", description = "更新指定的生命体征记录")
    @PutMapping("/{id}")
    public Result<VitalSignRecordDTO> update(
            @Parameter(description = "记录ID") @PathVariable Long id,
            @Valid @RequestBody VitalSignRecordDTO dto) {

        VitalSignRecordDTO updated = vitalSignService.update(id, dto);
        return Result.success(updated);
    }

    @Operation(summary = "删除记录", description = "删除指定的生命体征记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "记录ID") @PathVariable Long id) {

        vitalSignService.delete(id);
        return Result.success();
    }

    @Operation(summary = "获取时间范围内的记录", description = "获取患者指定时间范围内的生命体征记录")
    @GetMapping("/patients/{patientId}/range")
    public Result<List<VitalSignRecordDTO>> getByDateRange(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "开始时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @Parameter(description = "结束时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {

        List<VitalSignRecordDTO> records = vitalSignService.getByPatientIdAndDateRange(patientId, start, end);
        return Result.success(records);
    }

    @Operation(summary = "获取最近N条记录", description = "获取患者最近的生命体征记录")
    @GetMapping("/patients/{patientId}/recent")
    public Result<List<VitalSignRecordDTO>> getRecent(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "数量") @RequestParam(defaultValue = "10") int limit) {

        List<VitalSignRecordDTO> records = vitalSignService.getRecentByPatientId(patientId, limit);
        return Result.success(records);
    }

    // ==================== 趋势数据接口 ====================

    @Operation(summary = "血压趋势", description = "获取患者血压趋势数据")
    @GetMapping("/patients/{patientId}/trend/blood-pressure")
    public Result<List<Map<String, Object>>> getBloodPressureTrend(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "天数") @RequestParam(defaultValue = "30") int days) {

        List<Map<String, Object>> trend = vitalSignService.getBloodPressureTrend(patientId, days);
        return Result.success(trend);
    }

    @Operation(summary = "血糖趋势", description = "获取患者血糖趋势数据")
    @GetMapping("/patients/{patientId}/trend/blood-glucose")
    public Result<List<Map<String, Object>>> getBloodGlucoseTrend(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "天数") @RequestParam(defaultValue = "30") int days) {

        List<Map<String, Object>> trend = vitalSignService.getBloodGlucoseTrend(patientId, days);
        return Result.success(trend);
    }

    @Operation(summary = "心率趋势", description = "获取患者心率趋势数据")
    @GetMapping("/patients/{patientId}/trend/heart-rate")
    public Result<List<Map<String, Object>>> getHeartRateTrend(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "天数") @RequestParam(defaultValue = "30") int days) {

        List<Map<String, Object>> trend = vitalSignService.getHeartRateTrend(patientId, days);
        return Result.success(trend);
    }

    @Operation(summary = "体重趋势", description = "获取患者体重趋势数据")
    @GetMapping("/patients/{patientId}/trend/weight")
    public Result<List<Map<String, Object>>> getWeightTrend(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "天数") @RequestParam(defaultValue = "30") int days) {

        List<Map<String, Object>> trend = vitalSignService.getWeightTrend(patientId, days);
        return Result.success(trend);
    }

    // ==================== 统计接口 ====================

    @Operation(summary = "统计数据", description = "获取患者生命体征统计数据")
    @GetMapping("/patients/{patientId}/statistics")
    public Result<Map<String, Object>> getStatistics(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "天数") @RequestParam(defaultValue = "30") int days) {

        Map<String, Object> stats = vitalSignService.getStatistics(patientId, days);
        return Result.success(stats);
    }

    // ==================== 批量操作接口 ====================

    @Operation(summary = "批量导入", description = "批量导入生命体征数据")
    @PostMapping("/patients/{patientId}/batch")
    public Result<List<VitalSignRecordDTO>> batchImport(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @RequestBody List<VitalSignRecordDTO> records) {

        List<VitalSignRecordDTO> imported = vitalSignService.batchImport(patientId, records);
        return Result.success(imported);
    }

    @Operation(summary = "验证记录", description = "验证生命体征记录（医护人员操作）")
    @PostMapping("/{id}/verify")
    public Result<VitalSignRecordDTO> verify(
            @Parameter(description = "记录ID") @PathVariable Long id,
            @Parameter(description = "验证人ID") @RequestParam Long verifiedBy) {

        VitalSignRecordDTO verified = vitalSignService.verify(id, verifiedBy);
        return Result.success(verified);
    }
}
