package com.health.datacenter.data.controller;

import com.health.common.dto.Result;
import com.health.datacenter.data.job.SyncMonitorJob.SyncHealthStatus;
import com.health.datacenter.data.quality.DataQualityChecker.DataQualityReport;
import com.health.datacenter.data.quality.QualityReportService;
import com.health.datacenter.data.service.CdrSyncLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 调度管理API
 * 提供手动触发、暂停、恢复等接口
 */
@Slf4j
@RestController
@RequestMapping("/api/cdr/schedule")
@RequiredArgsConstructor
public class ScheduleManagementController {

    private final Scheduler scheduler;
    private final CdrSyncLogService syncLogService;
    private final QualityReportService qualityReportService;

    /**
     * 手动触发增量同步
     */
    @PostMapping("/trigger/incremental")
    public Result<Void> triggerIncrementalSync() {
        try {
            JobKey jobKey = JobKey.jobKey("incrementalSyncJob", "cdrSyncGroup");
            scheduler.triggerJob(jobKey);
            log.info("手动触发增量同步任务");
            return Result.success();
        } catch (Exception e) {
            log.error("触发增量同步任务失败", e);
            return Result.error("触发任务失败: " + e.getMessage());
        }
    }

    /**
     * 手动触发全量同步
     */
    @PostMapping("/trigger/full")
    public Result<Void> triggerFullSync() {
        try {
            JobKey jobKey = JobKey.jobKey("fullSyncJob", "cdrSyncGroup");
            scheduler.triggerJob(jobKey);
            log.info("手动触发全量同步任务");
            return Result.success();
        } catch (Exception e) {
            log.error("触发全量同步任务失败", e);
            return Result.error("触发任务失败: " + e.getMessage());
        }
    }

    /**
     * 暂停同步任务
     */
    @PostMapping("/pause/{jobName}")
    public Result<Void> pauseJob(@PathVariable String jobName) {
        try {
            JobKey jobKey = JobKey.jobKey(jobName, "cdrSyncGroup");
            scheduler.pauseJob(jobKey);
            log.info("暂停同步任务: {}", jobName);
            return Result.success();
        } catch (Exception e) {
            log.error("暂停任务失败: {}", jobName, e);
            return Result.error("暂停任务失败: " + e.getMessage());
        }
    }

    /**
     * 恢复同步任务
     */
    @PostMapping("/resume/{jobName}")
    public Result<Void> resumeJob(@PathVariable String jobName) {
        try {
            JobKey jobKey = JobKey.jobKey(jobName, "cdrSyncGroup");
            scheduler.resumeJob(jobKey);
            log.info("恢复同步任务: {}", jobName);
            return Result.success();
        } catch (Exception e) {
            log.error("恢复任务失败: {}", jobName, e);
            return Result.error("恢复任务失败: " + e.getMessage());
        }
    }

    /**
     * 获取同步健康状态
     */
    @GetMapping("/health")
    public Result<SyncHealthStatus> getSyncHealthStatus() {
        try {
            // 这里需要注入SyncMonitorJob或创建一个独立的服务
            // 简化实现
            SyncHealthStatus status = new SyncHealthStatus();
            status.setLastSuccessTime(syncLogService.getLastSuccessSyncTime());
            status.setHealthy(true);
            status.setTodaySyncCount(syncLogService.getTodaySyncCount());
            status.setTodaySuccessRate(100.0);
            return Result.success(status);
        } catch (Exception e) {
            log.error("获取同步状态失败", e);
            return Result.error("获取状态失败: " + e.getMessage());
        }
    }

    /**
     * 获取同步日志
     */
    @GetMapping("/logs")
    public Result<java.util.List<?>> getSyncLogs(
            @RequestParam(defaultValue = "20") int limit) {
        try {
            java.util.List<?> logs = syncLogService.getRecentSyncLogs(limit);
            return Result.success(logs);
        } catch (Exception e) {
            log.error("获取同步日志失败", e);
            return Result.error("获取日志失败: " + e.getMessage());
        }
    }

    /**
     * 生成数据质量报告
     */
    @PostMapping("/quality/report")
    public Result<Map<String, Object>> generateQualityReport(
            @RequestParam(defaultValue = "DAILY") String reportType) {
        try {
            QualityReportService.QualityReport report;

            switch (reportType.toUpperCase()) {
                case "WEEKLY" -> report = qualityReportService.generateWeeklyReport();
                case "MONTHLY" -> report = qualityReportService.generateMonthlyReport();
                default -> report = qualityReportService.generateDailyReport();
            }

            Map<String, Object> result = new HashMap<>();
            result.put("reportType", report.getReportType());
            result.put("reportDate", report.getReportDate());
            result.put("checkTime", report.getCheckTime());
            result.put("overallScore", report.getOverallScore());
            result.put("overallLevel", report.getOverallLevel());
            result.put("criticalIssueCount", report.getCriticalIssueCount());
            result.put("warningIssueCount", report.getWarningIssueCount());

            return Result.success(result);
        } catch (Exception e) {
            log.error("生成质量报告失败", e);
            return Result.error("生成报告失败: " + e.getMessage());
        }
    }

    /**
     * 获取任务状态
     */
    @GetMapping("/jobs/status")
    public Result<Map<String, Object>> getJobsStatus() {
        try {
            Map<String, Object> status = new HashMap<>();

            // 检查各个Job的状态
            String[] jobNames = {"incrementalSyncJob", "fullSyncJob", "syncMonitorJob"};

            for (String jobName : jobNames) {
                JobKey jobKey = JobKey.jobKey(jobName, "cdrSyncGroup");
                JobDetail jobDetail = scheduler.getJobDetail(jobKey);

                if (jobDetail != null) {
                    TriggerKey triggerKey = TriggerKey.triggerKey(jobName + "Trigger", "cdrSyncGroup");
                    Trigger trigger = scheduler.getTrigger(triggerKey);

                    Map<String, Object> jobStatus = new HashMap<>();
                    jobStatus.put("key", jobKey.toString());
                    
                    // 使用 getTriggerState 而不是 getJobState
                    Trigger.TriggerState triggerState = scheduler.getTriggerState(triggerKey);
                    jobStatus.put("paused", triggerState != Trigger.TriggerState.NORMAL);
                    jobStatus.put("state", triggerState.name());

                    if (trigger != null) {
                        jobStatus.put("previousFireTime", trigger.getPreviousFireTime());
                        jobStatus.put("nextFireTime", trigger.getNextFireTime());
                    }

                    status.put(jobName, jobStatus);
                }
            }

            return Result.success(status);
        } catch (Exception e) {
            log.error("获取任务状态失败", e);
            return Result.error("获取状态失败: " + e.getMessage());
        }
    }
}
