package com.health.intelligence.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 治疗推荐VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "治疗推荐方案")
public class TreatmentRecommendationVO {

    @Schema(description = "疾病名称")
    private String diseaseName;

    @Schema(description = "推荐等级")
    private String recommendationLevel;

    @Schema(description = "药物治疗方案")
    private MedicationPlan medicationPlan;

    @Schema(description = "非药物治疗建议")
    private List<String> nonPharmacologicalTherapy;

    @Schema(description = "生活方式建议")
    private LifestyleAdvice lifestyleAdvice;

    @Schema(description = "随访计划")
    private FollowUpPlan followUpPlan;

    @Schema(description = "注意事项")
    private List<String> precautions;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class MedicationPlan {
        @Schema(description = "一线药物")
        private List<String> firstLineMedications;

        @Schema(description = "二线药物")
        private List<String> secondLineMedications;

        @Schema(description = "用药方案说明")
        private String description;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class LifestyleAdvice {
        @Schema(description = "饮食建议")
        private List<String> diet;

        @Schema(description = "运动建议")
        private List<String> exercise;

        @Schema(description = "生活习惯")
        private List<String> habits;

        @Schema(description = "避免事项")
        private List<String> avoid;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class FollowUpPlan {
        @Schema(description = "随访频率")
        private String frequency;

        @Schema(description = "需要监测的指标")
        private List<String> monitoringIndicators;

        @Schema(description = "复查项目")
        private List<String> examinationItems;
    }
}
