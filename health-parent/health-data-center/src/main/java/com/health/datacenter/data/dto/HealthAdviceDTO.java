package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 健康建议DTO
 * 根据检验结果生成的个性化健康建议
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthAdviceDTO {

    /**
     * 建议ID
     */
    private Long adviceId;

    /**
     * 建议类型（DIET-饮食, EXERCISE-运动, LIFESTYLE-生活方式,
     * MEDICAL-医疗, RECHECK-复查, SPECIALIST-专科就诊）
     */
    private String adviceType;

    /**
     * 建议类型描述
     */
    private String adviceTypeDesc;

    /**
     * 建议标题
     */
    private String title;

    /**
     * 建议内容
     */
    private String content;

    /**
     * 建议详细说明
     */
    private String detailedDescription;

    /**
     * 优先级（HIGH-高, MEDIUM-中, LOW-低）
     */
    private String priority;

    /**
     * 优先级描述
     */
    private String priorityDesc;

    /**
     * 关联检验项目编码
     */
    private String relatedItemCode;

    /**
     * 关联检验项目名称
     */
    private String relatedItemName;

    /**
     * 建议来源（RULE-规则生成, AI-AI生成, MANUAL-人工添加）
     */
    private String source;

    /**
     * 是否需要立即执行
     */
    private Boolean immediate;

    /**
     * 建议执行时间（如：立即、一周内、一个月内等）
     */
    private String timeframe;

    /**
     * 预期效果
     */
    private String expectedOutcome;

    /**
     * 相关行动项列表
     */
    private java.util.List<String> actionItems;
}
