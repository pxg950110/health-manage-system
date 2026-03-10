package com.health.datacenter.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * 风险分析VO
 */
@Schema(description = "健康风险分析")
public class RiskAnalysisVO {

    @Schema(description = "总体风险等级")
    private RiskLevel overallRisk;

    @Schema(description = "总体风险评分")
    private Integer overallScore;

    @Schema(description = "各项风险评分")
    private List<RiskItem> riskItems;

    @Schema(description = "健康建议")
    private List<String> recommendations;

    @Schema(description = "需要关注的指标")
    private List<String> attentionMetrics;

    @Schema(description = "下次检查建议时间")
    private String nextCheckDate;

    @Schema(description = "分析时间")
    private String analysisTime;

    // Getters and Setters
    public RiskLevel getOverallRisk() {
        return overallRisk;
    }

    public void setOverallRisk(RiskLevel overallRisk) {
        this.overallRisk = overallRisk;
    }

    public Integer getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(Integer overallScore) {
        this.overallScore = overallScore;
    }

    public List<RiskItem> getRiskItems() {
        return riskItems;
    }

    public void setRiskItems(List<RiskItem> riskItems) {
        this.riskItems = riskItems;
    }

    public List<String> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations;
    }

    public List<String> getAttentionMetrics() {
        return attentionMetrics;
    }

    public void setAttentionMetrics(List<String> attentionMetrics) {
        this.attentionMetrics = attentionMetrics;
    }

    public String getNextCheckDate() {
        return nextCheckDate;
    }

    public void setNextCheckDate(String nextCheckDate) {
        this.nextCheckDate = nextCheckDate;
    }

    public String getAnalysisTime() {
        return analysisTime;
    }

    public void setAnalysisTime(String analysisTime) {
        this.analysisTime = analysisTime;
    }

    /**
     * 风险项目
     */
    @Schema(description = "风险项目")
    public static class RiskItem {
        @Schema(description = "风险类型")
        private String type;

        @Schema(description = "风险名称")
        private String name;

        @Schema(description = "风险评分")
        private Integer score;

        @Schema(description = "风险等级")
        private RiskLevel level;

        @Schema(description = "风险描述")
        private String description;

        @Schema(description = "改进建议")
        private String suggestion;

        // Getters and Setters
        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getScore() {
            return score;
        }

        public void setScore(Integer score) {
            this.score = score;
        }

        public RiskLevel getLevel() {
            return level;
        }

        public void setLevel(RiskLevel level) {
            this.level = level;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getSuggestion() {
            return suggestion;
        }

        public void setSuggestion(String suggestion) {
            this.suggestion = suggestion;
        }
    }

    /**
     * 风险等级枚举
     */
    public enum RiskLevel {
        LOW("低风险"),
        MEDIUM("中等风险"),
        HIGH("高风险"),
        CRITICAL("极高风险");

        private final String description;

        RiskLevel(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
