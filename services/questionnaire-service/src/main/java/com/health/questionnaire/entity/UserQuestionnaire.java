package com.health.questionnaire.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户问卷实体类
 */
@Data
@TableName("user_questionnaires")
public class UserQuestionnaire {

    /**
     * 问卷ID
     */
    @TableId(type = IdType.AUTO)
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
     * 答案（JSON格式）
     */
    private String answers;

    /**
     * 状态 (pending, in_progress, completed)
     */
    private String status;

    /**
     * AI分析结果（JSON格式）
     */
    private String aiAnalysis;

    /**
     * 完成时间
     */
    private LocalDateTime completedAt;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
