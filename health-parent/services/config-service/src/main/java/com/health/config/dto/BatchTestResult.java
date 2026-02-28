package com.health.config.dto;

import lombok.Data;
import java.util.List;

/**
 * 批量测试结果DTO
 */
@Data
public class BatchTestResult {
    /**
     * 模型ID
     */
    private Long modelId;

    /**
     * 开始时间
     */
    private java.util.Date startTime;

    /**
     * 结束时间
     */
    private java.util.Date endTime;

    /**
     * 总用例数
     */
    private Integer totalCases;

    /**
     * 成功数
     */
    private Integer successCount;

    /**
     * 失败数
     */
    private Integer failedCount;

    /**
     * 平均响应时间(ms)
     */
    private Double avgResponseTime;

    /**
     * 总Token数
     */
    private Integer totalTokens;

    /**
     * 总成本
     */
    private Double totalCost;

    /**
     * 测试用例结果列表
     */
    private List<TestCaseResult> caseResults;

    @Data
    public static class TestCaseResult {
        /**
         * 测试用例ID
         */
        private Long testCaseId;

        /**
         * 测试用例名称
         */
        private String testCaseName;

        /**
         * 输入
         */
        private String input;

        /**
         * 输出
         */
        private String output;

        /**
         * 是否成功
         */
        private boolean success;

        /**
         * 响应时间(ms)
         */
        private Integer responseTime;

        /**
         * 输入Token数
         */
        private Integer inputTokens;

        /**
         * 输出Token数
         */
        private Integer outputTokens;

        /**
         * 总Token数
         */
        private Integer totalTokens;

        /**
         * 成本
         */
        private Double cost;

        /**
         * 错误信息
         */
        private String errorMessage;
    }
}
