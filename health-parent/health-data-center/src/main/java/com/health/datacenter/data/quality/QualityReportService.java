package com.health.datacenter.data.quality;

import com.health.datacenter.data.quality.DataQualityChecker.DataQualityReport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据质量报告服务
 * 生成日报、周报、月报
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QualityReportService {

    private final DataQualityChecker dataQualityChecker;

    /**
     * 生成日报
     *
     * @return 日报
     */
    public QualityReport generateDailyReport() {
        log.info("生成数据质量日报: date={}", LocalDate.now());

        DataQualityReport report = dataQualityChecker.performFullCheck();

        QualityReport qualityReport = new QualityReport();
        qualityReport.setReportType(ReportType.DAILY);
        qualityReport.setReportDate(LocalDate.now());
        qualityReport.setCheckTime(report.getCheckTime());
        qualityReport.setOverallScore(report.getOverallScore());
        qualityReport.setOverallLevel(report.getOverallLevel().toString());
        qualityReport.setMetrics(report.getMetrics());
        qualityReport.setCriticalIssueCount(report.getCriticalIssueCount());
        qualityReport.setWarningIssueCount(report.getWarningIssueCount());

        log.info("日报生成完成: score={}, critical={}, warning={}",
                qualityReport.getOverallScore(),
                qualityReport.getCriticalIssueCount(),
                qualityReport.getWarningIssueCount());

        return qualityReport;
    }

    /**
     * 生成周报
     *
     * @return 周报
     */
    public QualityReport generateWeeklyReport() {
        log.info("生成数据质量周报: week={}", getWeekOfYear(LocalDate.now()));

        // 周报可以基于多次检查结果汇总
        // 这里简化为执行一次检查
        DataQualityReport report = dataQualityChecker.performFullCheck();

        QualityReport qualityReport = new QualityReport();
        qualityReport.setReportType(ReportType.WEEKLY);
        qualityReport.setReportDate(LocalDate.now());
        qualityReport.setCheckTime(report.getCheckTime());
        qualityReport.setOverallScore(report.getOverallScore());
        qualityReport.setOverallLevel(report.getOverallLevel().toString());
        qualityReport.setMetrics(report.getMetrics());
        qualityReport.setCriticalIssueCount(report.getCriticalIssueCount());
        qualityReport.setWarningIssueCount(report.getWarningIssueCount());

        return qualityReport;
    }

    /**
     * 生成月报
     *
     * @return 月报
     */
    public QualityReport generateMonthlyReport() {
        log.info("生成数据质量月报: month={}", LocalDate.now().getMonth());

        DataQualityReport report = dataQualityChecker.performFullCheck();

        QualityReport qualityReport = new QualityReport();
        qualityReport.setReportType(ReportType.MONTHLY);
        qualityReport.setReportDate(LocalDate.now());
        qualityReport.setCheckTime(report.getCheckTime());
        qualityReport.setOverallScore(report.getOverallScore());
        qualityReport.setOverallLevel(report.getOverallLevel().toString());
        qualityReport.setMetrics(report.getMetrics());
        qualityReport.setCriticalIssueCount(report.getCriticalIssueCount());
        qualityReport.setWarningIssueCount(report.getWarningIssueCount());

        return qualityReport;
    }

    /**
     * 获取报告摘要
     *
     * @param report 质量报告
     * @return 摘要文本
     */
    public String getReportSummary(QualityReport report) {
        StringBuilder summary = new StringBuilder();
        summary.append("数据质量").append(report.getReportType().getDescription()).append("\n");
        summary.append("报告日期: ").append(report.getReportDate()).append("\n");
        summary.append("检查时间: ").append(report.getCheckTime()).append("\n");
        summary.append("总体得分: ").append(String.format("%.2f", report.getOverallScore())).append("\n");
        summary.append("质量等级: ").append(report.getOverallLevel()).append("\n");
        summary.append("严重问题: ").append(report.getCriticalIssueCount()).append("\n");
        summary.append("警告问题: ").append(report.getWarningIssueCount()).append("\n");

        return summary.toString();
    }

    /**
     * 获取周数
     */
    private int getWeekOfYear(LocalDate date) {
        return date.getDayOfYear() / 7 + 1;
    }

    /**
     * 报告类型
     */
    public enum ReportType {
        DAILY("日报"),
        WEEKLY("周报"),
        MONTHLY("月报");

        private final String description;

        ReportType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 质量报告
     */
    public static class QualityReport {
        private ReportType reportType;
        private LocalDate reportDate;
        private LocalDateTime checkTime;
        private double overallScore;
        private String overallLevel;
        private List<?> metrics;  // DataQualityMetrics list
        private long criticalIssueCount;
        private long warningIssueCount;

        // Getters and Setters
        public ReportType getReportType() {
            return reportType;
        }

        public void setReportType(ReportType reportType) {
            this.reportType = reportType;
        }

        public LocalDate getReportDate() {
            return reportDate;
        }

        public void setReportDate(LocalDate reportDate) {
            this.reportDate = reportDate;
        }

        public LocalDateTime getCheckTime() {
            return checkTime;
        }

        public void setCheckTime(LocalDateTime checkTime) {
            this.checkTime = checkTime;
        }

        public double getOverallScore() {
            return overallScore;
        }

        public void setOverallScore(double overallScore) {
            this.overallScore = overallScore;
        }

        public String getOverallLevel() {
            return overallLevel;
        }

        public void setOverallLevel(String overallLevel) {
            this.overallLevel = overallLevel;
        }

        public List<?> getMetrics() {
            return metrics;
        }

        public void setMetrics(List<?> metrics) {
            this.metrics = metrics;
        }

        public long getCriticalIssueCount() {
            return criticalIssueCount;
        }

        public void setCriticalIssueCount(long criticalIssueCount) {
            this.criticalIssueCount = criticalIssueCount;
        }

        public long getWarningIssueCount() {
            return warningIssueCount;
        }

        public void setWarningIssueCount(long warningIssueCount) {
            this.warningIssueCount = warningIssueCount;
        }
    }
}
