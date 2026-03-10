package com.health.datacenter.questionnaire.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 提交问卷请求DTO
 */
@Data
public class SubmitQuestionnaireRequest {

    /**
     * 模板ID
     */
    @NotNull(message = "模板ID不能为空")
    private Long templateId;

    /**
     * 答案（JSON格式字符串）
     */
    @NotBlank(message = "答案不能为空")
    private String answers;

    /**
     * 状态 (pending, in_progress, completed)
     */
    private String status = "completed";
}
