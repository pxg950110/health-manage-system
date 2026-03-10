package com.health.intelligence.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 疾病分析VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "疾病分析结果")
public class DiseaseAnalysisVO {

    @Schema(description = "疾病名称")
    private String diseaseName;

    @Schema(description = "疾病编码")
    private String diseaseCode;

    @Schema(description = "匹配概率")
    private Double probability;

    @Schema(description = "匹配的症状数")
    private Integer matchedSymptoms;

    @Schema(description = "常见症状")
    private List<String> commonSymptoms;

    @Schema(description = "推荐的检查项目")
    private List<String> recommendedExaminations;

    @Schema(description = "推荐药物")
    private List<String> recommendedMedications;

    @Schema(description = "相关疾病")
    private List<RelatedDisease> relatedDiseases;

    @Schema(description = "预防建议")
    private String prevention;

    @Schema(description = "就医建议")
    private String medicalAdvice;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class RelatedDisease {
        @Schema(description = "相关疾病名称")
        private String name;

        @Schema(description = "关系类型（并发症/关联疾病/排除诊断等）")
        private String relationType;

        @Schema(description = "关联程度")
        private Double correlation;
    }
}
