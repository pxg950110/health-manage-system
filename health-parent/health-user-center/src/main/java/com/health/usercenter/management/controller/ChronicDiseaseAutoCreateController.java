package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import com.health.usercenter.management.dto.AutoCreateLogDTO;
import com.health.usercenter.management.dto.AutoCreateRequestDTO;
import com.health.usercenter.management.dto.AutoCreateResultDTO;
import com.health.usercenter.management.dto.PendingDiagnosisDTO;
import com.health.usercenter.management.entity.AutoCreateLog;
import com.health.usercenter.management.service.ChronicDiseaseAutoCreateService;
import com.health.usercenter.management.service.IcdCodeMatcher;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 慢病自动建档 Controller
 * <p>
 * 职责：接收请求、参数校验、调用Service、返回响应
 * </p>
 * <p>
 * 提供以下功能：
 * <ul>
 *   <li>手动触发建档</li>
 *   <li>查询建档日志</li>
 *   <li>查询待建档诊断</li>
 *   <li>启用/禁用自动建档</li>
 *   <li>统计建档数据</li>
 * </ul>
 * </p>
 *
 * @author Health Management System
 * @since 1.0.0
 */
@Slf4j
@Tag(name = "慢病自动建档", description = "慢病档案自动创建管理接口")
@RestController
@RequestMapping("/management/chronic/auto-create")
@RequiredArgsConstructor
@Validated
public class ChronicDiseaseAutoCreateController {

    /**
     * 慢病自动建档服务
     */
    private final ChronicDiseaseAutoCreateService autoCreateService;

    /**
     * ICD编码匹配器
     */
    private final IcdCodeMatcher icdCodeMatcher;

    // ==================== 手动建档 ====================

    /**
     * 手动触发建档
     * <p>
     * 根据提供的诊断信息手动创建慢病档案
     * </p>
     *
     * @param request 建档请求
     * @return 建档结果
     */
    @Operation(summary = "手动触发建档", description = "根据诊断信息手动创建慢病档案")
    @PostMapping("/manual")
    public Result<AutoCreateResultDTO> manualCreate(@Valid @RequestBody AutoCreateRequestDTO request) {
        log.info("收到手动建档请求，患者ID: {}", request.getPatientId());

        AutoCreateResultDTO result = autoCreateService.manualCreate(request, null);

        if (Boolean.TRUE.equals(result.getSuccess())) {
            return Result.success("建档成功", result);
        } else if (Boolean.TRUE.equals(result.getAlreadyExists())) {
            return Result.success("档案已存在", result);
        } else {
            return Result.error(result.getMessage());
        }
    }

    /**
     * 根据诊断ID触发建档
     * <p>
     * 根据已存在的诊断记录创建慢病档案
     * </p>
     *
     * @param diagnosisId 诊断ID
     * @return 建档结果
     */
    @Operation(summary = "根据诊断ID触发建档", description = "根据已存在的诊断记录创建慢病档案")
    @PostMapping("/diagnosis/{diagnosisId}")
    public Result<AutoCreateResultDTO> createByDiagnosis(
            @Parameter(description = "诊断ID") @PathVariable Long diagnosisId) {
        log.info("收到根据诊断ID建档请求，诊断ID: {}", diagnosisId);

        AutoCreateResultDTO result = autoCreateService.autoCreateByDiagnosis(
                diagnosisId,
                com.health.usercenter.management.entity.AutoCreateLog.Source.MANUAL
        );

        if (Boolean.TRUE.equals(result.getSuccess())) {
            return Result.success("建档成功", result);
        } else if (Boolean.TRUE.equals(result.getAlreadyExists())) {
            return Result.success("档案已存在", result);
        } else {
            return Result.error(result.getMessage());
        }
    }

    // ==================== 建档日志查询 ====================

    /**
     * 查询建档日志
     * <p>
     * 支持按患者ID、状态、触发源等条件查询建档日志
     * </p>
     *
     * @param patientId 患者ID（可选）
     * @param status    建档状态（可选）
     * @param source    触发源（可选）
     * @param page      页码，默认0
     * @param size      每页大小，默认20
     * @return 建档日志分页结果
     */
    @Operation(summary = "查询建档日志", description = "分页查询建档日志，支持多条件筛选")
    @GetMapping("/logs")
    public Result<Map<String, Object>> getLogs(
            @Parameter(description = "患者ID") @RequestParam(required = false) Long patientId,
            @Parameter(description = "建档状态") @RequestParam(required = false) String status,
            @Parameter(description = "触发源") @RequestParam(required = false) String source,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {

        Page<AutoCreateLog> logPage = autoCreateService.getLogs(patientId, status, source, page, size);

        Map<String, Object> response = new HashMap<>();
        response.put("content", convertToDTOList(logPage.getContent()));
        response.put("totalElements", logPage.getTotalElements());
        response.put("totalPages", logPage.getTotalPages());
        response.put("currentPage", page);
        response.put("pageSize", size);

        return Result.success(response);
    }

    /**
     * 根据ID查询建档日志详情
     *
     * @param logId 日志ID
     * @return 建档日志详情
     */
    @Operation(summary = "查询建档日志详情", description = "根据ID查询建档日志详情")
    @GetMapping("/logs/{logId}")
    public Result<AutoCreateLogDTO> getLogDetail(
            @Parameter(description = "日志ID") @PathVariable Long logId) {

        AutoCreateLog log = autoCreateService.getLogById(logId);
        if (log == null) {
            return Result.notFound("建档日志不存在");
        }

        return Result.success(convertToDTO(log));
    }

    // ==================== 待建档诊断 ====================

    /**
     * 查询待建档诊断列表
     * <p>
     * 查询符合条件的慢病诊断但尚未创建档案的诊断记录
     * </p>
     *
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @param limit     最大数量，默认50
     * @return 待建档诊断列表
     */
    @Operation(summary = "查询待建档诊断", description = "查询待建档的慢病诊断列表")
    @GetMapping("/pending")
    public Result<List<PendingDiagnosisDTO>> getPendingDiagnoses(
            @Parameter(description = "开始日期") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "最大数量") @RequestParam(defaultValue = "50") int limit) {

        List<PendingDiagnosisDTO> pendingList = autoCreateService.getPendingDiagnoses(
                startDate, endDate, limit);

        return Result.success(pendingList);
    }

    // ==================== 自动建档控制 ====================

    /**
     * 启用自动建档功能
     *
     * @return 操作结果
     */
    @Operation(summary = "启用自动建档", description = "启用慢病档案自动创建功能")
    @PostMapping("/enable")
    public Result<String> enableAutoCreate() {
        autoCreateService.enableAutoCreate();
        log.info("自动建档功能已启用");
        return Result.success("自动建档功能已启用");
    }

    /**
     * 禁用自动建档功能
     *
     * @return 操作结果
     */
    @Operation(summary = "禁用自动建档", description = "禁用慢病档案自动创建功能")
    @PostMapping("/disable")
    public Result<String> disableAutoCreate() {
        autoCreateService.disableAutoCreate();
        log.info("自动建档功能已禁用");
        return Result.success("自动建档功能已禁用");
    }

    /**
     * 获取自动建档功能状态
     *
     * @return 功能状态
     */
    @Operation(summary = "获取自动建档状态", description = "获取自动建档功能是否启用")
    @GetMapping("/status")
    public Result<Map<String, Object>> getAutoCreateStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("enabled", autoCreateService.isAutoCreateEnabled());
        return Result.success(status);
    }

    // ==================== 批量处理 ====================

    /**
     * 批量处理待建档诊断
     *
     * @param limit 最大处理数量，默认10
     * @return 处理结果列表
     */
    @Operation(summary = "批量处理待建档诊断", description = "批量处理待建档诊断，创建慢病档案")
    @PostMapping("/batch-process")
    public Result<List<AutoCreateResultDTO>> batchProcess(
            @Parameter(description = "最大处理数量") @RequestParam(defaultValue = "10") int limit) {

        log.info("开始批量处理待建档诊断，数量: {}", limit);
        List<AutoCreateResultDTO> results = autoCreateService.processPendingDiagnoses(limit);

        Map<String, Object> summary = new HashMap<>();
        long successCount = results.stream().filter(r -> Boolean.TRUE.equals(r.getSuccess())).count();
        long existsCount = results.stream().filter(r -> Boolean.TRUE.equals(r.getAlreadyExists())).count();
        long failedCount = results.stream().filter(r -> !Boolean.TRUE.equals(r.getSuccess()) &&
                                                          !Boolean.TRUE.equals(r.getAlreadyExists())).count();

        summary.put("total", results.size());
        summary.put("success", successCount);
        summary.put("exists", existsCount);
        summary.put("failed", failedCount);

        log.info("批量处理完成: {}", summary);

        return Result.success("批量处理完成", results);
    }

    // ==================== 配置管理 ====================

    /**
     * 刷新ICD编码匹配配置
     *
     * @return 操作结果
     */
    @Operation(summary = "刷新ICD编码配置", description = "从数据库重新加载ICD编码匹配配置")
    @PostMapping("/refresh-config")
    public Result<String> refreshConfig() {
        autoCreateService.refreshMatcherConfig();
        return Result.success("配置刷新成功");
    }

    /**
     * 获取支持的慢病类型列表
     *
     * @return 慢病类型列表
     */
    @Operation(summary = "获取支持的慢病类型", description = "获取系统支持的所有慢病类型及其ICD编码范围")
    @GetMapping("/supported-types")
    public Result<List<IcdCodeMatcher.ChronicDiseaseTypeInfo>> getSupportedTypes() {
        return Result.success(autoCreateService.getSupportedTypes());
    }

    // ==================== 统计分析 ====================

    /**
     * 获取建档统计数据
     *
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @return 统计数据
     */
    @Operation(summary = "获取建档统计", description = "获取慢病建档的统计数据")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics(
            @Parameter(description = "开始日期") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        Map<String, Object> stats = autoCreateService.getStatistics(startDate, endDate);
        return Result.success(stats);
    }

    /**
     * 清理旧日志
     *
     * @param beforeDate 清理此日期之前的日志
     * @return 删除数量
     */
    @Operation(summary = "清理旧日志", description = "删除指定日期之前的建档日志")
    @DeleteMapping("/logs/clean")
    public Result<Map<String, Object>> cleanOldLogs(
            @Parameter(description = "日期，删除此日期之前的日志") @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate beforeDate) {

        int count = autoCreateService.cleanOldLogs(beforeDate);
        Map<String, Object> result = new HashMap<>();
        result.put("deletedCount", count);
        result.put("beforeDate", beforeDate);

        return Result.success("清理完成", result);
    }

    // ==================== 辅助方法 ====================

    /**
     * 转换实体列表为DTO列表
     *
     * @param logs 实体列表
     * @return DTO列表
     */
    private List<AutoCreateLogDTO> convertToDTOList(List<AutoCreateLog> logs) {
        return logs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 转换实体为DTO
     *
     * @param log 实体
     * @return DTO
     */
    private AutoCreateLogDTO convertToDTO(AutoCreateLog log) {
        AutoCreateLogDTO dto = AutoCreateLogDTO.builder()
                .id(log.getId())
                .patientId(log.getPatientId())
                .patientName(log.getPatientName())
                .patientNo(log.getPatientNo())
                .diagnosisId(log.getDiagnosisId())
                .diagnosisCode(log.getDiagnosisCode())
                .diagnosisName(log.getDiagnosisName())
                .chronicRecordId(log.getChronicRecordId())
                .source(log.getSource())
                .status(log.getStatus())
                .errorMessage(log.getErrorMessage())
                .details(log.getDetails())
                .durationMs(log.getDurationMs())
                .operatorId(log.getOperatorId())
                .operatorName(log.getOperatorName())
                .createdAt(log.getCreatedAt())
                .updatedAt(log.getUpdatedAt())
                .build();

        // 设置状态描述
        dto.setStatusDescription(getStatusDescription(log.getStatus()));
        dto.setSourceDescription(getSourceDescription(log.getSource()));

        return dto;
    }

    /**
     * 获取状态描述
     *
     * @param status 状态代码
     * @return 状态描述
     */
    private String getStatusDescription(String status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case "SUCCESS":
                return "建档成功";
            case "FAILED":
                return "建档失败";
            case "EXISTS":
                return "档案已存在";
            case "SKIPPED":
                return "已跳过";
            case "PENDING":
                return "待处理";
            default:
                return status;
        }
    }

    /**
     * 获取触发源描述
     *
     * @param source 触发源代码
     * @return 触发源描述
     */
    private String getSourceDescription(String source) {
        if (source == null) {
            return "";
        }
        switch (source) {
            case "AUTO":
                return "自动触发";
            case "MANUAL":
                return "手动触发";
            case "SCHEDULED":
                return "定时任务";
            case "BATCH":
                return "批量处理";
            default:
                return source;
        }
    }
}


