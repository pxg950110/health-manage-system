package com.health.questionnaire.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建问卷模板请求DTO
 */
@Data
public class CreateTemplateRequest {

    /**
     * 标题
     */
    @NotBlank(message = "标题不能为空")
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
     * 问题列表（JSON格式字符串）
     */
    @NotBlank(message = "问题列表不能为空")
    private String questions;
}
