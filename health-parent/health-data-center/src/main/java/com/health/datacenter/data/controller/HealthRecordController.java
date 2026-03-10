package com.health.datacenter.data.controller;

import com.health.datacenter.data.dto.CreateHealthRecordRequest;
import com.health.datacenter.data.dto.HealthRecordDTO;
import com.health.datacenter.data.service.HealthRecordService;
import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 健康记录控制器
 */
@Slf4j
@RestController
@RequestMapping("/health/records")
@RequiredArgsConstructor
@Tag(name = "健康记录接口", description = "健康记录管理相关接口")
public class HealthRecordController {

    private final HealthRecordService healthRecordService;

    /**
     * 创建健康记录
     */
    @PostMapping
    @Operation(summary = "创建健康记录", description = "创建新的健康记录")
    public Result<HealthRecordDTO> createHealthRecord(@Valid @RequestBody CreateHealthRecordRequest request) {
        HealthRecordDTO record = healthRecordService.createHealthRecord(request);
        return Result.success("健康记录创建成功", record);
    }

    /**
     * 获取健康记录详情
     */
    @GetMapping("/{recordId}")
    @Operation(summary = "获取健康记录详情", description = "根据记录ID获取健康记录详细信息")
    public Result<HealthRecordDTO> getHealthRecord(
            @Parameter(description = "记录ID") @PathVariable Long recordId) {
        HealthRecordDTO record = healthRecordService.getHealthRecordById(recordId);
        return Result.success(record);
    }

    /**
     * 获取当前用户的健康记录列表
     */
    @GetMapping
    @Operation(summary = "获取健康记录列表", description = "分页获取当前用户的健康记录列表")
    public Result<PageResult<HealthRecordDTO>> getHealthRecords(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "记录类型") @RequestParam(required = false) String recordType) {
        PageResult<HealthRecordDTO> result = healthRecordService.getHealthRecords(current, size, recordType);
        return Result.success(result);
    }

    /**
     * 更新健康记录
     */
    @PutMapping("/{recordId}")
    @Operation(summary = "更新健康记录", description = "更新指定的健康记录")
    public Result<HealthRecordDTO> updateHealthRecord(
            @Parameter(description = "记录ID") @PathVariable Long recordId,
            @Valid @RequestBody CreateHealthRecordRequest request) {
        HealthRecordDTO record = healthRecordService.updateHealthRecord(recordId, request);
        return Result.success("健康记录更新成功", record);
    }

    /**
     * 删除健康记录
     */
    @DeleteMapping("/{recordId}")
    @Operation(summary = "删除健康记录", description = "删除指定的健康记录")
    public Result<Void> deleteHealthRecord(
            @Parameter(description = "记录ID") @PathVariable Long recordId) {
        healthRecordService.deleteHealthRecord(recordId);
        return Result.success("健康记录删除成功", null);
    }
}
