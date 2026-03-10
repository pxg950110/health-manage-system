package com.health.datacenter.questionnaire.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class QuestionnaireTemplateDTO {

    private Long id;

    private String title;

    private String description;

    private String diseaseType;

    private String category;

    private String version;

    private String questions;

    private List<QuestionDTO> questionList;

    private Integer isActive;

    private Long createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    private Long submissionCount;

    private Long completedCount;
}
