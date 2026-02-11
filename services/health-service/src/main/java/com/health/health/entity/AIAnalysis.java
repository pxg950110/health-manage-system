package com.health.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI分析记录实体类
 */
@Data
@TableName("ai_analyses")
public class AIAnalysis {

    /**
     * 分析ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 分析类型 (risk_assessment, diagnosis_suggestion, questionnaire_analysis, health_advice)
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
     * 置信度分数 (0-1)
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
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
