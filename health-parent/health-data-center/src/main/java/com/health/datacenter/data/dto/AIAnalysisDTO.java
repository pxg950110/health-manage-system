package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI分析记录DTO
 */
@Data
public class AIAnalysisDTO {

    /**
     * 分析ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 分析类型
     */
    private String analysisType;

    /**
     * 输入数据（JSON格式）
     */
    private String inputData;

    /**
     * 分析结果（JSON格式）
     */
    private String result;

    /**
     * 置信度分数
     */
    private BigDecimal confidenceScore;

    /**
     * 使用的模型名称
     */
    private String modelUsed;

    /**
     * 推荐建议（JSON格式）
     */
    private String recommendations;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
