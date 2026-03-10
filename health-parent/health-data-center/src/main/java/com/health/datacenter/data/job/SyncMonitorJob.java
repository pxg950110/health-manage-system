package com.health.datacenter.data.job;

import com.health.datacenter.data.quality.QualityAlertService;
import com.health.datacenter.data.quality.QualityReportService;
import com.health.datacenter.data.service.CdrSyncLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 同步状态监控Job
 * 监控同步任务状态和延迟
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SyncMonitorJob extends QuartzJobBean {

    private final CdrSyncLogService syncLogService;
    private final QualityReportService qualityReportService;

    @Autowired(required = false)
    private QualityAlertService qualityAlertService;

    @Override
    protected void executeInternal(org.quartz.JobExecutionContext context) throws org.quartz.JobExecutionException {
        log.info("开始执行同步状态监控任务");

        try {
            // 1. 检查同步状态
            checkSyncStatus();

            // 2. 检查同步延迟
            checkSyncDelay();

            // 3. 生成质量报告
            generateQualityReport();

            log.info("同步状态监控任务完成");

        } catch (Exception e) {
            log.error("同步状态监控任务失败", e);
            throw new org.quartz.JobExecutionException(e);
        }
    }

    /**
     * 检查同步状态
     */
    private void checkSyncStatus() {
        log.debug("检查同步状态");

        // 检查最近的同步记录
        var recentLogs = syncLogService.getRecentSyncLogs(10);

        if (recentLogs.isEmpty()) {
            log.warn("未找到最近的同步记录");
            return;
        }

        // 统计成功和失败次数
        long successCount = recentLogs.stream()
                .filter(log -> "SUCCESS".equals(log.getStatus()))
                .count();

        long failureCount = recentLogs.size() - successCount;

        log.info("同步状态统计: total={}, success={}, failure={}",
                recentLogs.size(), successCount, failureCount);

        // 如果失败率过高，发出告警
        if (recentLogs.size() >= 5 && failureCount > recentLogs.size() / 2) {
            log.warn("同步失败率过高: {}/{}", failureCount, recentLogs.size());
            // 可以发送告警通知
        }
    }

    /**
     * 检查同步延迟
     */
    private void checkSyncDelay() {
        log.debug("检查同步延迟");

        LocalDateTime lastSuccessTime = syncLogService.getLastSuccessSyncTime();

        if (lastSuccessTime == null) {
            log.warn("未找到成功的同步记录");
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        long hoursSinceLastSync = java.time.Duration.between(lastSuccessTime, now).toHours();

        log.info("距离上次成功同步: {}小时", hoursSinceLastSync);

        // 如果超过4小时未同步，发出告警
        if (hoursSinceLastSync > 4) {
            log.warn("同步延迟超过阈值: {}小时", hoursSinceLastSync);
        }

        // 检查各类型数据的同步延迟
        checkDataDelay("DIAGNOSIS");
        checkDataDelay("LAB_REPORT");
        checkDataDelay("PRESCRIPTION");
    }

    /**
     * 检查特定类型数据的同步延迟
     */
    private void checkDataDelay(String dataType) {
        LocalDateTime lastSyncTime = syncLogService.getLastSuccessSyncTimeByType(dataType);

        if (lastSyncTime == null) {
            log.warn("未找到{}的成功同步记录", dataType);
            return;
        }

        long hoursSinceLastSync = java.time.Duration.between(lastSyncTime, LocalDateTime.now()).toHours();

        if (hoursSinceLastSync > 24) {
            log.warn("{}同步延迟超过24小时: {}小时", dataType, hoursSinceLastSync);
        }
    }

    /**
     * 生成数据质量报告
     */
    private void generateQualityReport() {
        log.debug("生成数据质量报告");

        try {
            var report = qualityReportService.generateDailyReport();

            log.info("数据质量报告生成完成: score={}, level={}",
                    report.getOverallScore(), report.getOverallLevel());

            // 检查并发送告警
            if (qualityAlertService != null) {
                qualityAlertService.checkAndSendAlert(report);
            }

        } catch (Exception e) {
            log.error("生成数据质量报告失败", e);
        }
    }

    /**
     * 获取同步健康状态
     */
    public SyncHealthStatus getSyncHealthStatus() {
        SyncHealthStatus status = new SyncHealthStatus();

        // 最后成功同步时间
        LocalDateTime lastSuccessTime = syncLogService.getLastSuccessSyncTime();
        status.setLastSuccessTime(lastSuccessTime);

        // 是否健康（2小时内有成功同步）
        boolean isHealthy = lastSuccessTime != null &&
                java.time.Duration.between(lastSuccessTime, LocalDateTime.now()).toHours() < 2;
        status.setHealthy(isHealthy);

        // 今日同步次数
        long todaySyncCount = syncLogService.getTodaySyncCount();
        status.setTodaySyncCount(todaySyncCount);

        // 今日成功率
        var todayLogs = syncLogService.getTodaySyncLogs();
        if (!todayLogs.isEmpty()) {
            long successCount = todayLogs.stream()
                    .filter(log -> "SUCCESS".equals(log.getStatus()))
                    .count();
            status.setTodaySuccessRate((double) successCount / todayLogs.size() * 100);
        } else {
            status.setTodaySuccessRate(0.0);
        }

        return status;
    }

    /**
     * 同步健康状态
     */
    public static class SyncHealthStatus {
        private LocalDateTime lastSuccessTime;
        private boolean healthy;
        private long todaySyncCount;
        private double todaySuccessRate;

        // Getters and Setters
        public LocalDateTime getLastSuccessTime() {
            return lastSuccessTime;
        }

        public void setLastSuccessTime(LocalDateTime lastSuccessTime) {
            this.lastSuccessTime = lastSuccessTime;
        }

        public boolean isHealthy() {
            return healthy;
        }

        public void setHealthy(boolean healthy) {
            this.healthy = healthy;
        }

        public long getTodaySyncCount() {
            return todaySyncCount;
        }

        public void setTodaySyncCount(long todaySyncCount) {
            this.todaySyncCount = todaySyncCount;
        }

        public double getTodaySuccessRate() {
            return todaySuccessRate;
        }

        public void setTodaySuccessRate(double todaySuccessRate) {
            this.todaySuccessRate = todaySuccessRate;
        }
    }
}
