package com.health.intelligence.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 药物详情VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "药物详情")
public class MedicationDetailVO {

    @Schema(description = "药物编码")
    private String code;

    @Schema(description = "通用名")
    private String genericName;

    @Schema(description = "商品名")
    private String brandName;

    @Schema(description = "药物类别")
    private String category;

    @Schema(description = "剂型")
    private String dosageForm;

    @Schema(description = "药物描述")
    private String description;

    @Schema(description = "适应症")
    private String indications;

    @Schema(description = "禁忌症")
    private String contraindications;

    @Schema(description = "常见副作用")
    private List<String> sideEffects;

    @Schema(description = "用法用量")
    private String dosage;

    @Schema(description = "注意事项")
    private String precautions;

    @Schema(description = "是否处方药")
    private Boolean isPrescription;

    @Schema(description = "治疗的疾病")
    private List<String> treatedDiseases;

    @Schema(description = "缓解的症状")
    private List<String> relievedSymptoms;

    @Schema(description = "药物相互作用")
    private List<InteractionRef> interactions;

    /**
     * 药物相互作用引用（内部类）
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "药物相互作用")
    public static class InteractionRef {

        @Schema(description = "相互作用药物名称")
        private String drugName;

        @Schema(description = "相互作用类型")
        private String interactionType;

        @Schema(description = "相互作用描述")
        private String description;

        @Schema(description = "严重程度（轻微、中度、严重）")
        private String severity;

        @Schema(description = "处理建议")
        private String recommendation;
    }
}
