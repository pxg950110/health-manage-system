package com.health.intelligence.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 疾病详情VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "疾病详情")
public class DiseaseDetailVO {

    @Schema(description = "疾病编码")
    private String code;

    @Schema(description = "疾病名称")
    private String name;

    @Schema(description = "疾病类别")
    private String category;

    @Schema(description = "疾病描述")
    private String description;

    @Schema(description = "严重程度")
    private String severity;

    @Schema(description = "是否慢性病")
    private Boolean isChronic;

    @Schema(description = "是否传染病")
    private Boolean isInfectious;

    @Schema(description = "常见症状")
    private List<String> commonSymptoms;

    @Schema(description = "推荐药物")
    private List<MedicationRef> recommendedMedications;

    @Schema(description = "推荐检查")
    private List<String> recommendedExaminations;

    @Schema(description = "治疗方案")
    private String treatment;

    @Schema(description = "预防措施")
    private String prevention;

    @Schema(description = "并发症风险")
    private List<String> complications;

    @Schema(description = "相关疾病")
    private List<RelatedDisease> relatedDiseases;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class MedicationRef {
        @Schema(description = "药物名称")
        private String name;

        @Schema(description = "适应症")
        private String indication;

        @Schema(description = "用法")
        private String usage;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class RelatedDisease {
        @Schema(description = "疾病名称")
        private String name;

        @Schema(description = "关系类型")
        private String relationType;
    }
}
