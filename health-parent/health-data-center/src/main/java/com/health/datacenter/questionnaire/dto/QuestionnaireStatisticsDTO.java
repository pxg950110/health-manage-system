package com.health.datacenter.questionnaire.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class QuestionnaireStatisticsDTO {

    private Long templateId;

    private String templateTitle;

    private Long totalSubmissions;

    private Long completedSubmissions;

    private Long pendingSubmissions;

    private Double completionRate;

    private LocalDateTime lastSubmissionTime;

    private List<QuestionStatisticsDTO> questionStatistics;

    @Data
    public static class QuestionStatisticsDTO {
        private Long questionId;
        private String questionText;
        private String questionType;
        private Long totalResponses;
        private Map<String, Long> optionDistribution;
        private Double averageScore;
        private String mostCommonAnswer;
    }
}
