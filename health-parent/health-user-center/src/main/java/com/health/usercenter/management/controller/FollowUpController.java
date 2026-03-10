package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import com.health.usercenter.management.entity.ChronicDiseaseRecord;
import com.health.usercenter.management.entity.FollowUpRecord;
import com.health.usercenter.management.service.FollowUpService;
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
 * 随访管理 Controller (MVC模式)
 */
@Tag(name = "随访管理", description = "随访记录管理接口")
@RestController
@RequestMapping("/management/follow-ups")
@RequiredArgsConstructor
public class FollowUpController {

    private final FollowUpService followUpService;

    // ==================== 随访记录管理 ====================

    @Operation(summary = "创建随访记录", description = "创建新的随访记录")
    @PostMapping
    public Result<FollowUpRecord> create(@RequestBody FollowUpRecord record) {
        FollowUpRecord created = followUpService.create(record);
        return Result.success(created);
    }

    @Operation(summary = "获取随访详情", description = "根据ID获取随访记录详情")
    @GetMapping("/{id}")
    public Result<FollowUpRecord> getById(@PathVariable Long id) {
        FollowUpRecord record = followUpService.getById(id);
        return Result.success(record);
    }

    @Operation(summary = "更新随访记录", description = "更新随访记录信息")
    @PutMapping("/{id}")
    public Result<FollowUpRecord> update(
            @PathVariable Long id,
            @RequestBody FollowUpRecord record) {
        FollowUpRecord updated = followUpService.update(id, record);
        return Result.success(updated);
    }

    @Operation(summary = "删除随访记录", description = "删除指定的随访记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        followUpService.delete(id);
        return Result.success();
    }

    // ==================== 分页查询 ====================

    @Operation(summary = "分页查询随访列表", description = "支持多条件分页查询")
    @GetMapping("/search")
    public Result<Page<FollowUpRecord>> search(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "患者ID") @RequestParam(required = false) Long patientId,
            @Parameter(description = "慢病档案ID") @RequestParam(required = false) Long chronicRecordId,
            @Parameter(description = "随访类型") @RequestParam(required = false) String followUpType,
            @Parameter(description = "开始日期") @RequestParam(required = false) LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) LocalDate endDate,
            @Parameter(description = "病情评估") @RequestParam(required = false) String conditionAssessment) {
        
        Page<FollowUpRecord> result = followUpService.search(
            page, size, patientId, chronicRecordId, followUpType, conditionAssessment, startDate, endDate);
        return Result.success(result);
    }

    // ==================== 按患者/慢病查询 ====================

    @Operation(summary = "获取患者的随访记录", description = "获取指定患者的所有随访记录")
    @GetMapping("/patient/{patientId}")
    public Result<List<FollowUpRecord>> getByPatientId(@PathVariable Long patientId) {
        List<FollowUpRecord> records = followUpService.getByPatientId(patientId);
        return Result.success(records);
    }

    @Operation(summary = "获取慢病的随访记录", description = "获取慢病档案的所有随访记录")
    @GetMapping("/chronic/{chronicRecordId}")
    public Result<List<FollowUpRecord>> getByChronicRecordId(@PathVariable Long chronicRecordId) {
        List<FollowUpRecord> records = followUpService.getByChronicRecordId(chronicRecordId);
        return Result.success(records);
    }

    // ==================== 待随访管理 ====================

    @Operation(summary = "获取待随访列表", description = "获取即将到期的随访计划")
    @GetMapping("/pending")
    public Result<List<ChronicDiseaseRecord>> getPendingFollowUps(
            @RequestParam(defaultValue = "7") int days) {
        List<ChronicDiseaseRecord> records = followUpService.getPendingFollowUps(days);
        return Result.success(records);
    }

    @Operation(summary = "获取逾期随访", description = "获取已过期的随访计划")
    @GetMapping("/overdue")
    public Result<List<ChronicDiseaseRecord>> getOverdueFollowUps() {
        List<ChronicDiseaseRecord> records = followUpService.getOverdueFollowUps();
        return Result.success(records);
    }

    // ==================== 随访完成 ====================

    @Operation(summary = "完成随访", description = "完成一次随访记录")
    @PostMapping("/{id}/complete")
    public Result<FollowUpRecord> complete(
            @PathVariable Long id,
            @RequestBody FollowUpRecord data) {
        FollowUpRecord record = followUpService.complete(id, data);
        return Result.success(record);
    }

    // ==================== 统计 ====================

    @Operation(summary = "获取随访统计", description = "获取随访管理统计数据")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = followUpService.getStatistics();
        return Result.success(stats);
    }
}

