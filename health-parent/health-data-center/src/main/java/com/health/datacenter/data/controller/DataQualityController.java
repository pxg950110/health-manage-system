package com.health.datacenter.data.controller;

import com.health.common.dto.Result;
import com.health.datacenter.data.quality.DataQualityChecker;
import com.health.datacenter.data.quality.DataQualityChecker.DataQualityReport;
import com.health.datacenter.data.quality.QualityAlertService;
import com.health.datacenter.data.quality.QualityReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据质量管理API
 */
@Slf4j
@RestController
@RequestMapping("/api/cdr/quality")
@RequiredArgsConstructor
public class DataQualityController {

    private final DataQualityChecker dataQualityChecker;
    private final QualityReportService qualityReportService;

    @Autowired(required = false)
    private QualityAlertService qualityAlertService;

    /**
     * 执行完整的数据质量检查
     */
    @PostMapping("/check")
    public Result<DataQualityReport> performQualityCheck() {
        try {
            log.info("执行数据质量检查");
            DataQualityReport report = dataQualityChecker.performFullCheck();
            return Result.success(report);
        } catch (Exception e) {
            log.error("数据质量检查失败", e);
            return Result.error("检查失败: " + e.getMessage());
        }
    }

    /**
     * 生成质量报告
     */
    @PostMapping("/report")
    public Result<QualityReportService.QualityReport> generateReport(
            @RequestParam(defaultValue = "DAILY") String reportType) {
        try {
            QualityReportService.QualityReport report;

            switch (reportType.toUpperCase()) {
                case "WEEKLY" -> report = qualityReportService.generateWeeklyReport();
                case "MONTHLY" -> report = qualityReportService.generateMonthlyReport();
                default -> report = qualityReportService.generateDailyReport();
            }

            return Result.success(report);
        } catch (Exception e) {
            log.error("生成质量报告失败", e);
            return Result.error("生成报告失败: " + e.getMessage());
        }
    }

    /**
     * 获取质量指标摘要
     */
    @GetMapping("/summary")
    public Result<Map<String, Object>> getQualitySummary() {
        try {
            DataQualityReport report = dataQualityChecker.performFullCheck();

            Map<String, Object> summary = new HashMap<>();
            summary.put("overallScore", report.getOverallScore());
            summary.put("overallLevel", report.getOverallLevel().toString());
            summary.put("criticalIssueCount", report.getCriticalIssueCount());
            summary.put("warningIssueCount", report.getWarningIssueCount());
            summary.put("checkTime", report.getCheckTime());
            summary.put("metricCount", report.getMetrics().size());

            return Result.success(summary);
        } catch (Exception e) {
            log.error("获取质量摘要失败", e);
            return Result.error("获取摘要失败: " + e.getMessage());
        }
    }

    /**
     * 获取告警阈值
     */
    @GetMapping("/alert/threshold")
    public Result<Map<String, Object>> getAlertThreshold() {
        if (qualityAlertService == null) {
            return Result.error("告警服务未配置");
        }
        Map<String, Object> config = new HashMap<>();
        config.put("threshold", qualityAlertService.getAlertThreshold());
        return Result.success(config);
    }

    /**
     * 设置告警阈值
     */
    @PostMapping("/alert/threshold")
    public Result<Void> setAlertThreshold(@RequestParam double threshold) {
        if (qualityAlertService == null) {
            return Result.error("告警服务未配置");
        }
        try {
            if (threshold < 0 || threshold > 100) {
                return Result.error("阈值必须在0-100之间");
            }
            qualityAlertService.setAlertThreshold(threshold);
            log.info("质量告警阈值已更新: {}", threshold);
            return Result.success();
        } catch (Exception e) {
            log.error("设置告警阈值失败", e);
            return Result.error("设置阈值失败: " + e.getMessage());
        }
    }

    /**
     * 验证数据格式
     */
    @PostMapping("/validate")
    public Result<Map<String, Object>> validateData(
            @RequestParam String dataType,
            @RequestParam String value) {

        boolean valid = false;
        String message = "";

        switch (dataType.toUpperCase()) {
            case "ID_CARD" -> {
                valid = dataQualityChecker.isValidIdCard(value);
                message = valid ? "身份证号格式正确" : "身份证号格式错误";
            }
            case "PHONE" -> {
                valid = dataQualityChecker.isValidPhone(value);
                message = valid ? "手机号格式正确" : "手机号格式错误";
            }
            case "ICD_CODE" -> {
                valid = dataQualityChecker.isValidIcdCode(value);
                message = valid ? "ICD编码格式正确" : "ICD编码格式错误";
            }
            default -> {
                return Result.error("不支持的数据类型: " + dataType);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("valid", valid);
        result.put("message", message);
        result.put("dataType", dataType);
        result.put("value", value);

        return Result.success(result);
    }

    /**
     * 获取质量指标详情
     */
    @GetMapping("/metrics")
    public Result<List<?>> getQualityMetrics() {
        try {
            DataQualityReport report = dataQualityChecker.performFullCheck();
            return Result.success(report.getMetrics());
        } catch (Exception e) {
            log.error("获取质量指标失败", e);
            return Result.error("获取指标失败: " + e.getMessage());
        }
    }
}
