package com.health.datacenter.questionnaire.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateQuestionRequest {

    @NotNull(message = "模板ID不能为空")
    private Long templateId;

    @NotBlank(message = "问题文本不能为空")
    private String questionText;

    @NotBlank(message = "问题类型不能为空")
    private String questionType;

    private String options;

    @NotNull(message = "是否必答不能为空")
    private Boolean required = true;

    private Integer orderNum;
}
