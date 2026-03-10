package com.health.datacenter.data.metrics;

import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 数据质量指标
 * 定义完整性、准确性、一致性、及时性、唯一性等指标
 */
@Getter
public class DataQualityMetrics {

    /**
     * 指标类型
     */
    public enum MetricType {
        COMPLETENESS,   // 完整性
        ACCURACY,      // 准确性
        CONSISTENCY,   // 一致性
        TIMELINESS,    // 及时性
        UNIQUENESS     // 唯一性
    }

    /**
     * 指标级别
     */
    public enum MetricLevel {
        GOOD,      // 良好 (>95%)
        WARNING,   // 警告 (85%-95%)
        CRITICAL   // 严重 (<85%)
    }

    private final String metricName;
    private final MetricType metricType;
    private final double score;           // 0-100
    private final MetricLevel level;
    private final long totalRecords;
    private final long validRecords;
    private final long invalidRecords;
    private final LocalDateTime measureTime;
    private final String dataSource;
    private final String description;

    public DataQualityMetrics(String metricName, MetricType metricType, double score,
                             long totalRecords, long validRecords, long invalidRecords,
                             String dataSource, String description) {
        this.metricName = metricName;
        this.metricType = metricType;
        this.score = score;
        this.totalRecords = totalRecords;
        this.validRecords = validRecords;
        this.invalidRecords = invalidRecords;
        this.dataSource = dataSource;
        this.description = description;
        this.measureTime = LocalDateTime.now();
        this.level = calculateLevel(score);
    }

    private MetricLevel calculateLevel(double score) {
        if (score >= 95) {
            return MetricLevel.GOOD;
        } else if (score >= 85) {
            return MetricLevel.WARNING;
        } else {
            return MetricLevel.CRITICAL;
        }
    }

    /**
     * 创建完整性指标
     */
    public static DataQualityMetrics completeness(String fieldName, long total, long nonNull,
                                                  String dataSource) {
        double score = total > 0 ? (nonNull * 100.0 / total) : 100;
        return new DataQualityMetrics(
                fieldName + "_COMPLETENESS",
                MetricType.COMPLETENESS,
                score,
                total,
                nonNull,
                total - nonNull,
                dataSource,
                "字段完整性: 非空记录占比"
        );
    }

    /**
     * 创建准确性指标
     */
    public static DataQualityMetrics accuracy(String fieldName, long total, long valid,
                                             String dataSource) {
        double score = total > 0 ? (valid * 100.0 / total) : 100;
        return new DataQualityMetrics(
                fieldName + "_ACCURACY",
                MetricType.ACCURACY,
                score,
                total,
                valid,
                total - valid,
                dataSource,
                "字段准确性: 格式正确的记录占比"
        );
    }

    /**
     * 创建一致性指标
     */
    public static DataQualityMetrics consistency(String checkName, long total, long consistent,
                                                String dataSource) {
        double score = total > 0 ? (consistent * 100.0 / total) : 100;
        return new DataQualityMetrics(
                checkName + "_CONSISTENCY",
                MetricType.CONSISTENCY,
                score,
                total,
                consistent,
                total - consistent,
                dataSource,
                "数据一致性: 关联数据匹配的记录占比"
        );
    }

    /**
     * 创建及时性指标
     */
    public static DataQualityMetrics timeliness(String dataName, long total, long timely,
                                               int delayMinutes, String dataSource) {
        double score = total > 0 ? (timely * 100.0 / total) : 100;
        return new DataQualityMetrics(
                dataName + "_TIMELINESS",
                MetricType.TIMELINESS,
                score,
                total,
                timely,
                total - timely,
                dataSource,
                "数据及时性: 延迟<" + delayMinutes + "分钟的记录占比"
        );
    }

    /**
     * 创建唯一性指标
     */
    public static DataQualityMetrics uniqueness(String fieldName, long total, long unique,
                                               String dataSource) {
        double score = total > 0 ? (unique * 100.0 / total) : 100;
        return new DataQualityMetrics(
                fieldName + "_UNIQUENESS",
                MetricType.UNIQUENESS,
                score,
                total,
                unique,
                total - unique,
                dataSource,
                "字段唯一性: 唯一记录占比"
        );
    }
}
