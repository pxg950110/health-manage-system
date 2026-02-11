package com.health.questionnaire.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 问卷模板DTO
 */
@Data
public class QuestionnaireTemplateDTO {

    /**
     * 模板ID
     */
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 描述
     */
    private String description;

    /**
     * 疾病类型
     */
    private String diseaseType;

    /**
     * 问题列表（JSON格式）
     */
    private String questions;

    /**
     * 是否激活
     */
    private Integer isActive;

    /**
     * 创建者ID
     */
    private Long createdBy;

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
