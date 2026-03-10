package com.health.datacenter.questionnaire.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户问卷DTO
 */
@Data
public class UserQuestionnaireDTO {

    /**
     * 问卷ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 模板标题
     */
    private String templateTitle;

    /**
     * 答案（JSON格式）
     */
    private String answers;

    /**
     * 状态
     */
    private String status;

    /**
     * AI分析结果（JSON格式）
     */
    private String aiAnalysis;

    /**
     * 完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completedAt;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
