package com.health.datacenter.questionnaire.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class QuestionDTO {

    private Long id;

    private Long templateId;

    @NotBlank(message = "问题文本不能为空")
    private String questionText;

    @NotBlank(message = "问题类型不能为空")
    private String questionType;

    private String options;

    @NotNull(message = "是否必答不能为空")
    private Boolean required = true;

    private Integer orderNum;

    @Data
    public static class OptionItem {
        private String value;
        private String label;
        private Integer score;
    }
}
