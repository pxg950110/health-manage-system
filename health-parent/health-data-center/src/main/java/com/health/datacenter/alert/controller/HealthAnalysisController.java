package com.health.datacenter.alert.controller;

import com.health.datacenter.alert.service.HealthAnalysisService;
import com.health.datacenter.alert.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
// import org.springframework.security.access.prepost.PreAuthorize; // Security not configured yet
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 健康数据分析接口
 * 提供健康数据的聚合统计和分析功能
 */
@Tag(name = "健康数据分析", description = "健康数据的聚合统计和分析API")
@RestController
@RequestMapping("/api/analysis")
public class HealthAnalysisController {

    private final HealthAnalysisService analysisService;

    public HealthAnalysisController(HealthAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    /**
     * 获取患者健康数据概览
     */
    @Operation(summary = "获取患者健康数据概览", description = "获取患者的健康数据统计概览")
    @GetMapping("/overview/{patientId}")
    // @PreAuthorize("hasAuthority('PATIENT_VIEW')")
    public ResponseEntity<ApiResponse<HealthOverviewVO>> getPatientOverview(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {
        HealthOverviewVO overview = analysisService.getPatientOverview(patientId);
        return ResponseEntity.ok(ApiResponse.success(overview));
    }

    /**
     * 获取健康指标趋势
     */
    @Operation(summary = "获取健康指标趋势", description = "获取指定时间范围内的健康指标趋势数据")
    @GetMapping("/trend/{patientId}")
    // @PreAuthorize("hasAuthority('PATIENT_VIEW')")
    public ResponseEntity<ApiResponse<List<MetricTrendVO>>> getMetricTrend(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "指标类型") @RequestParam String metricType,
            @Parameter(description = "开始日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        List<MetricTrendVO> trend = analysisService.getMetricTrend(patientId, metricType, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(trend));
    }

    /**
     * 获取健康数据统计
     */
    @Operation(summary = "获取健康数据统计", description = "获取健康数据的统计分析")
    @GetMapping("/statistics/{patientId}")
    // @PreAuthorize("hasAuthority('PATIENT_VIEW')")
    public ResponseEntity<ApiResponse<HealthStatisticsVO>> getHealthStatistics(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "统计类型") @RequestParam(defaultValue = "week") String period) {
        HealthStatisticsVO statistics = analysisService.getHealthStatistics(patientId, period);
        return ResponseEntity.ok(ApiResponse.success(statistics));
    }

    /**
     * 获取健康数据对比
     */
    @Operation(summary = "获取健康数据对比", description = "与历史数据或标准值进行对比")
    @GetMapping("/comparison/{patientId}")
    // @PreAuthorize("hasAuthority('PATIENT_VIEW')")
    public ResponseEntity<ApiResponse<HealthComparisonVO>> getHealthComparison(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "对比周期") @RequestParam(defaultValue = "last_month") String compareWith) {
        HealthComparisonVO comparison = analysisService.getHealthComparison(patientId, compareWith);
        return ResponseEntity.ok(ApiResponse.success(comparison));
    }

    /**
     * 获取健康风险分析
     */
    @Operation(summary = "获取健康风险分析", description = "分析患者的健康风险等级和建议")
    @GetMapping("/risk-analysis/{patientId}")
    // @PreAuthorize("hasAuthority('PATIENT_VIEW')")
    public ResponseEntity<ApiResponse<RiskAnalysisVO>> getRiskAnalysis(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {
        RiskAnalysisVO riskAnalysis = analysisService.getRiskAnalysis(patientId);
        return ResponseEntity.ok(ApiResponse.success(riskAnalysis));
    }

    /**
     * 获取异常健康数据列表
     */
    @Operation(summary = "获取异常健康数据列表", description = "获取超出正常范围的健康数据记录")
    @GetMapping("/abnormal/{patientId}")
    // @PreAuthorize("hasAuthority('PATIENT_VIEW')")
    public ResponseEntity<ApiResponse<PageResult<AbnormalDataVO>>> getAbnormalData(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "数据类型") @RequestParam(required = false) String dataType,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size) {
        PageResult<AbnormalDataVO> abnormalData = analysisService.getAbnormalData(patientId, dataType, page, size);
        return ResponseEntity.ok(ApiResponse.success(abnormalData));
    }

    /**
     * 获取健康数据完成度
     */
    @Operation(summary = "获取健康数据完成度", description = "分析患者健康数据的记录完整度")
    @GetMapping("/completion/{patientId}")
    // @PreAuthorize("hasAuthority('PATIENT_VIEW')")
    public ResponseEntity<ApiResponse<DataCompletionVO>> getDataCompletion(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {
        DataCompletionVO completion = analysisService.getDataCompletion(patientId);
        return ResponseEntity.ok(ApiResponse.success(completion));
    }

    /**
     * 批量获取患者健康分析
     */
    @Operation(summary = "批量获取患者健康分析", description = "批量获取多个患者的健康分析数据")
    @PostMapping("/batch")
    // @PreAuthorize("hasAuthority('PATIENT_VIEW')")
    public ResponseEntity<ApiResponse<Map<Long, HealthOverviewVO>>> batchGetPatientOverview(
            @RequestBody List<Long> patientIds) {
        Map<Long, HealthOverviewVO> overviews = analysisService.batchGetPatientOverview(patientIds);
        return ResponseEntity.ok(ApiResponse.success(overviews));
    }

    /**
     * 导出健康数据报告
     */
    @Operation(summary = "导出健康数据报告", description = "生成并导出患者的健康数据分析报告")
    @GetMapping("/export/{patientId}")
    // @PreAuthorize("hasAuthority('PATIENT_EXPORT')")
    public ResponseEntity<byte[]> exportHealthReport(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "报告格式") @RequestParam(defaultValue = "pdf") String format,
            @Parameter(description = "报告类型") @RequestParam(defaultValue = "comprehensive") String reportType) {
        byte[] report = analysisService.exportHealthReport(patientId, format, reportType);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=health-report-" + patientId + "." + format)
                .header("Content-Type", "application/" + format)
                .body(report);
    }
}
