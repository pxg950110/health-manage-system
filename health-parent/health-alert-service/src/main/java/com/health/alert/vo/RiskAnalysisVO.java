package com.health.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 风险分析VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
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
    }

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
