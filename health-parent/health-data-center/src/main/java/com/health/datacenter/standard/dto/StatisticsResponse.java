package com.health.datacenter.standard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 数据统计响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsResponse {
    /**
     * ICD-10疾病诊断数据量
     */
    private Long diagnosisCount;

    /**
     * ICD-9手术操作数据量
     */
    private Long operationCount;

    /**
     * 药品数据量
     */
    private Long drugCount;

    /**
     * 临床指南数据量
     */
    private Long guidelineCount;

    /**
     * 总数据量
     */
    private Long totalCount;

    /**
     * 总访问次数
     */
    private Long totalAccessCount;

    /**
     * 最后更新时间
     */
    private LocalDateTime lastUpdateTime;

    /**
     * 当前版本号
     */
    private String currentVersion;

    /**
     * 各表访问统计
     */
    private TableStatistics tables;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TableStatistics {
        private TableAccessStatistics diagnosis;
        private TableAccessStatistics operation;
        private TableAccessStatistics drug;
        private TableAccessStatistics guideline;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TableAccessStatistics {
        private String tableName;
        private Long totalCount;
        private Long queryCount;
        private Long downloadCount;
        private Long apiCount;
        private LocalDateTime lastAccessTime;
    }
}
