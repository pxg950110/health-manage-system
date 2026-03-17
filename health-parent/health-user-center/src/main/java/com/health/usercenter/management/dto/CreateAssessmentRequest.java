package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

/**
 * 创建专病评估请求DTO
 */
@Schema(description = "创建专病评估请求")
public class CreateAssessmentRequest {

    @Schema(description = "评估类型(initial/follow_up/annual/special)")
    private String assessmentType;

    @Schema(description = "评估日期")
    private LocalDate assessmentDate;

    @Schema(description = "评估人ID")
    private Long assessorId;

    @Schema(description = "评估人姓名")
    private String assessorName;

    @Schema(description = "评估项目详情(JSON)", required = true)
    private String items;

    @Schema(description = "总分")
    private Integer totalScore;

    @Schema(description = "风险等级(low/medium/high/very_high)")
    private String riskLevel;

    @Schema(description = "建议")
    private String recommendations;

    @Schema(description = "备注")
    private String notes;

    // Getters and Setters
    public String getAssessmentType() { return assessmentType; }
    public void setAssessmentType(String assessmentType) { this.assessmentType = assessmentType; }

    public LocalDate getAssessmentDate() { return assessmentDate; }
    public void setAssessmentDate(LocalDate assessmentDate) { this.assessmentDate = assessmentDate; }

    public Long getAssessorId() { return assessorId; }
    public void setAssessorId(Long assessorId) { this.assessorId = assessorId; }

    public String getAssessorName() { return assessorName; }
    public void setAssessorName(String assessorName) { this.assessorName = assessorName; }

    public String getItems() { return items; }
    public void setItems(String items) { this.items = items; }

    public Integer getTotalScore() { return totalScore; }
    public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public String getRecommendations() { return recommendations; }
    public void setRecommendations(String recommendations) { this.recommendations = recommendations; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
