package com.health.datacenter.chronicdisease.controller;

import com.health.common.context.UserContext;
import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import com.health.datacenter.chronicdisease.dto.*;
import com.health.datacenter.chronicdisease.entity.PatientChronicDiseaseRecord;
import com.health.datacenter.chronicdisease.entity.FollowUpRecord;
import com.health.datacenter.chronicdisease.service.PatientChronicDiseaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 患者专病记录控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/chronic-disease-patients")
@RequiredArgsConstructor
@Tag(name = "患者专病管理", description = "基于CDR的患者专病管理接口")
@SecurityRequirement(name = "bearer-auth")
public class PatientChronicDiseaseController {

    private final PatientChronicDiseaseService patientService;

    // ========== 患者识别 ==========

    /**
     * 扫描识别新患者
     */
    @PostMapping("/scan")
    @Operation(summary = "扫描新患者", description = "根据专病配置扫描识别新患者")
    public Result<PatientChronicDiseaseService.ScanResultDTO> scanNewPatients(
            @Parameter(description = "专病ID") @RequestParam String diseaseId) {

        PatientChronicDiseaseService.ScanResultDTO result = patientService.scanNewPatients(diseaseId);
        return Result.success("扫描完成", result);
    }

    /**
     * 刷新患者数据
     */
    @PostMapping("/{empi}/refresh")
    @Operation(summary = "刷新患者数据", description = "从CDR刷新患者最新数据")
    public Result<PatientChronicDiseaseDTO> refreshPatientData(
            @Parameter(description = "患者EMPI") @PathVariable String empi,
            @Parameter(description = "疾病代码") @RequestParam String diseaseCode) {

        PatientChronicDiseaseRecord record = patientService.refreshPatientData(empi, diseaseCode);
        return Result.success("刷新成功", convertToDTO(record));
    }

    /**
     * 批量刷新患者数据
     */
    @PostMapping("/batch-refresh")
    @Operation(summary = "批量刷新", description = "批量刷新专病患者数据")
    public Result<PatientChronicDiseaseService.BatchRefreshResultDTO> batchRefresh(
            @Parameter(description = "疾病代码") @RequestParam String diseaseCode) {

        PatientChronicDiseaseService.BatchRefreshResultDTO result = patientService.batchRefreshPatientData(diseaseCode);
        return Result.success("批量刷新完成", result);
    }

    // ========== 患者列表 ==========

    /**
     * 获取患者列表
     */
    @GetMapping
    @Operation(summary = "获取患者列表", description = "分页获取专病患者列表")
    public Result<PageResult<PatientChronicDiseaseDTO>> listPatients(
            @Parameter(description = "疾病代码") @RequestParam String diseaseCode,
            @Parameter(description = "搜索关键字") @RequestParam(required = false) String keyword,
            @Parameter(description = "风险等级") @RequestParam(required = false) String riskLevel,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int pageSize) {

        PatientQueryRequest request = new PatientQueryRequest();
        request.setDiseaseId(diseaseCode);
        request.setKeyword(keyword);
        request.setRiskLevel(riskLevel);
        request.setPage(page);
        request.setPageSize(pageSize);

        PageResult<PatientChronicDiseaseDTO> result = patientService.listPatients(request);
        return Result.success(result);
    }

    /**
     * 获取患者详情
     */
    @GetMapping("/{empi}")
    @Operation(summary = "获取患者详情", description = "获取患者专病详细信息")
    public Result<PatientChronicDiseaseDTO> getPatientDetail(
            @Parameter(description = "患者EMPI") @PathVariable String empi,
            @Parameter(description = "疾病代码") @RequestParam String diseaseCode) {

        PatientChronicDiseaseDTO detail = patientService.getPatientDetail(empi, diseaseCode);
        return Result.success(detail);
    }

    /**
     * 获取患者摘要
     */
    @GetMapping("/{empi}/summary")
    @Operation(summary = "获取患者摘要", description = "获取患者简要信息")
    public Result<PatientSummaryDTO> getPatientSummary(
            @Parameter(description = "患者EMPI") @PathVariable String empi,
            @Parameter(description = "疾病代码") @RequestParam String diseaseCode) {

        PatientSummaryDTO summary = patientService.getPatientSummary(empi, diseaseCode);
        return Result.success(summary);
    }

    // ========== 指标数据 ==========

    /**
     * 获取患者当前指标
     */
    @GetMapping("/{empi}/indicators")
    @Operation(summary = "获取当前指标", description = "获取患者当前指标值")
    public Result<Map<String, IndicatorValueDTO>> getCurrentIndicators(
            @Parameter(description = "患者EMPI") @PathVariable String empi,
            @Parameter(description = "疾病代码") @RequestParam String diseaseCode) {

        Map<String, IndicatorValueDTO> indicators = patientService.getCurrentIndicators(empi, diseaseCode);
        return Result.success(indicators);
    }

    /**
     * 获取当前指标值（别名）
     */
    @GetMapping("/{empi}/indicators/current")
    @Operation(summary = "获取当前指标值", description = "获取患者当前指标值（别名接口）")
    public Result<Map<String, IndicatorValueDTO>> getCurrentIndicatorsAlias(
            @Parameter(description = "患者EMPI") @PathVariable String empi,
            @Parameter(description = "疾病代码") @RequestParam String diseaseCode) {

        return getCurrentIndicators(empi, diseaseCode);
    }

    /**
     * 获取指标历史
     */
    @GetMapping("/{empi}/indicators/{indicatorCode}/history")
    @Operation(summary = "获取指标历史", description = "获取单个指标的历史数据")
    public Result<List<IndicatorHistoryDTO>> getIndicatorHistory(
            @Parameter(description = "患者EMPI") @PathVariable String empi,
            @Parameter(description = "指标代码") @PathVariable String indicatorCode,
            @Parameter(description = "疾病代码") @RequestParam String diseaseCode,
            @Parameter(description = "数量限制") @RequestParam(defaultValue = "20") int limit) {

        List<IndicatorHistoryDTO> history = patientService.getIndicatorHistory(empi, diseaseCode, indicatorCode, limit);
        return Result.success(history);
    }

    /**
     * 获取指标趋势
     */
    @GetMapping("/{empi}/trends")
    @Operation(summary = "获取指标趋势", description = "获取单个指标的趋势数据")
    public Result<IndicatorTrendDTO> getIndicatorTrend(
            @Parameter(description = "患者EMPI") @PathVariable String empi,
            @Parameter(description = "疾病代码") @RequestParam String diseaseCode,
            @Parameter(description = "指标代码") @RequestParam String indicatorCode,
            @Parameter(description = "时间周期") @RequestParam(defaultValue = "6m") String period) {

        IndicatorTrendDTO trend = patientService.getIndicatorTrend(empi, diseaseCode, indicatorCode, period);
        return Result.success(trend);
    }

    /**
     * 批量获取指标趋势
     */
    @PostMapping("/{empi}/trends/batch")
    @Operation(summary = "批量获取趋势", description = "批量获取多个指标的趋势")
    public Result<Map<String, IndicatorTrendDTO>> getIndicatorTrends(
            @Parameter(description = "患者EMPI") @PathVariable String empi,
            @RequestBody TrendBatchRequest request) {

        Map<String, IndicatorTrendDTO> trends = new java.util.HashMap<>();
        for (String code : request.getIndicatorCodes()) {
            IndicatorTrendDTO trend = patientService.getIndicatorTrend(empi, request.getDiseaseCode(), code, request.getPeriod());
            if (trend != null) {
                trends.put(code, trend);
            }
        }
        return Result.success(trends);
    }

    // ========== 历史数据 ==========

    /**
     * 获取患者CDR历史
     */
    @GetMapping("/{empi}/history")
    @Operation(summary = "获取历史记录", description = "获取患者CDR历史数据")
    public Result<PatientHistoryDTO> getPatientHistory(
            @Parameter(description = "患者EMPI") @PathVariable String empi,
            @Parameter(description = "疾病代码") @RequestParam String diseaseCode,
            @Parameter(description = "数据类型") @RequestParam(required = false) List<String> types,
            @Parameter(description = "数量限制") @RequestParam(defaultValue = "20") int limit) {

        PatientHistoryDTO history = patientService.getPatientHistory(empi, diseaseCode, types, limit);
        return Result.success(history);
    }

    // ========== 风险评估 ==========

    /**
     * 更新风险等级
     */
    @PatchMapping("/{empi}/risk-level")
    @Operation(summary = "更新风险等级", description = "手动更新患者风险等级")
    public Result<Void> updateRiskLevel(
            @Parameter(description = "患者EMPI") @PathVariable String empi,
            @RequestBody RiskLevelUpdateRequest request) {

        String operator = String.valueOf(UserContext.getCurrentUserId());
        patientService.updateRiskLevel(empi, request.getDiseaseCode(), request.getRiskLevel(), request.getReason());
        return Result.success("风险等级更新成功", null);
    }

    /**
     * 批量计算风险等级
     */
    @PostMapping("/calculate-risk")
    @Operation(summary = "批量计算风险", description = "批量重新计算患者风险等级")
    public Result<PatientChronicDiseaseService.RiskCalculationResultDTO> calculateRiskLevels(
            @Parameter(description = "疾病代码") @RequestParam String diseaseCode) {

        PatientChronicDiseaseService.RiskCalculationResultDTO result = patientService.calculateRiskLevels(diseaseCode);
        return Result.success("风险计算完成", result);
    }

    // ========== 统计 ==========

    /**
     * 获取统计数据
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取统计数据", description = "获取专病统计数据")
    public Result<DiseaseStatisticsDTO> getStatistics(
            @Parameter(description = "疾病代码") @RequestParam String diseaseCode,
            @Parameter(description = "统计周期") @RequestParam(required = false) String period) {

        DiseaseStatisticsDTO stats = patientService.getStatistics(diseaseCode, period);
        return Result.success(stats);
    }

    /**
     * 获取待随访患者
     */
    @GetMapping("/pending-follow-ups")
    @Operation(summary = "获取待随访患者", description = "获取待随访和过期随访患者列表")
    public Result<PageResult<PendingFollowUpDTO>> getPendingFollowUps(
            @Parameter(description = "疾病代码") @RequestParam String diseaseCode,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int pageSize) {

        PageResult<PendingFollowUpDTO> result = patientService.getPendingFollowUps(diseaseCode, page, pageSize);
        return Result.success(result);
    }

    // ========== 随访管理 ==========

    /**
     * 获取患者随访记录列表
     */
    @GetMapping("/{empi}/follow-ups")
    @Operation(summary = "获取随访列表", description = "获取患者随访记录列表")
    public Result<PageResult<FollowUpRecordDTO>> getFollowUps(
            @Parameter(description = "患者EMPI") @PathVariable String empi,
            @Parameter(description = "疾病代码") @RequestParam String diseaseCode,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int pageSize) {

        PageResult<FollowUpRecordDTO> result = patientService.getFollowUps(empi, diseaseCode, page, pageSize);
        return Result.success(result);
    }

    /**
     * 获取随访详情
     */
    @GetMapping("/{empi}/follow-ups/{followUpId}")
    @Operation(summary = "获取随访详情", description = "获取单条随访记录详情")
    public Result<FollowUpRecordDTO> getFollowUpDetail(
            @Parameter(description = "患者EMPI") @PathVariable String empi,
            @Parameter(description = "随访ID") @PathVariable String followUpId,
            @Parameter(description = "疾病代码") @RequestParam String diseaseCode) {

        FollowUpRecordDTO detail = patientService.getFollowUpDetail(empi, diseaseCode, followUpId);
        return Result.success(detail);
    }

    /**
     * 创建随访记录
     */
    @PostMapping("/{empi}/follow-ups")
    @Operation(summary = "创建随访", description = "创建新的随访记录")
    public Result<FollowUpRecordDTO> createFollowUp(
            @Parameter(description = "患者EMPI") @PathVariable String empi,
            @Valid @RequestBody FollowUpCreateRequest request) {

        String operator = String.valueOf(UserContext.getCurrentUserId());
        FollowUpRecordDTO record = patientService.createFollowUp(empi, request, operator);
        return Result.success("随访记录创建成功", record);
    }

    /**
     * 更新随访记录
     */
    @PutMapping("/{empi}/follow-ups/{followUpId}")
    @Operation(summary = "更新随访", description = "更新随访记录")
    public Result<FollowUpRecordDTO> updateFollowUp(
            @Parameter(description = "患者EMPI") @PathVariable String empi,
            @Parameter(description = "随访ID") @PathVariable String followUpId,
            @Valid @RequestBody FollowUpUpdateRequest request) {

        String operator = String.valueOf(UserContext.getCurrentUserId());
        FollowUpRecordDTO record = patientService.updateFollowUp(empi, followUpId, request, operator);
        return Result.success("随访记录更新成功", record);
    }

    /**
     * 删除随访记录
     */
    @DeleteMapping("/{empi}/follow-ups/{followUpId}")
    @Operation(summary = "删除随访", description = "删除随访记录")
    public Result<Void> deleteFollowUp(
            @Parameter(description = "患者EMPI") @PathVariable String empi,
            @Parameter(description = "随访ID") @PathVariable String followUpId,
            @Parameter(description = "疾病代码") @RequestParam String diseaseCode) {

        patientService.deleteFollowUp(empi, diseaseCode, followUpId);
        return Result.success("随访记录删除成功", null);
    }

    // ========== 私有方法 ==========

    private PatientChronicDiseaseDTO convertToDTO(PatientChronicDiseaseRecord record) {
        PatientChronicDiseaseDTO dto = new PatientChronicDiseaseDTO();
        dto.setId(String.valueOf(record.getId()));
        dto.setEmpi(record.getEmpi());
        dto.setDiseaseCode(record.getDiseaseCode());
        dto.setPatientName(record.getPatientName());
        dto.setGender(record.getGender());
        dto.setBirthDate(record.getBirthDate());
        dto.setPhone(record.getPhone());
        dto.setDiagnosisDate(record.getDiagnosisDate());
        dto.setRiskLevel(record.getRiskLevel().name());
        dto.setRiskScore(record.getRiskScore());
        dto.setFollowUpStatus(record.getFollowUpStatus());
        dto.setCreatedAt(record.getCreatedAt());
        dto.setUpdatedAt(record.getUpdatedAt());
        return dto;
    }

    // ========== 请求DTO ==========

    @lombok.Data
    public static class TrendBatchRequest {
        private String diseaseCode;
        private List<String> indicatorCodes;
        private String period = "6m";
    }

    @lombok.Data
    public static class RiskLevelUpdateRequest {
        private String diseaseCode;
        private String riskLevel;
        private String reason;
    }
}
