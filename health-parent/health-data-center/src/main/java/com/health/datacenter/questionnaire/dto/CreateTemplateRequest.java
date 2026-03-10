package com.health.datacenter.questionnaire.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class CreateTemplateRequest {

    @NotBlank(message = "标题不能为空")
    private String title;

    private String description;

    private String diseaseType;

    private String category;

    private String version = "1.0";

    private String questions;

    private List<CreateQuestionRequest> questionList;
}
