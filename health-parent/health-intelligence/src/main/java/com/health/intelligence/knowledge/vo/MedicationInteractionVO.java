package com.health.intelligence.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 药物相互作用分析VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "药物相互作用分析")
public class MedicationInteractionVO {

    @Schema(description = "药物1")
    private String medication1;

    @Schema(description = "药物2")
    private String medication2;

    @Schema(description = "相互作用类型（严重/中度/轻微）")
    private String interactionType;

    @Schema(description = "相互作用描述")
    private String description;

    @Schema(description = "风险等级（1-5）")
    private Integer riskLevel;

    @Schema(description = "建议措施")
    private String recommendation;

    @Schema(description = "是否需要避免同时使用")
    private Boolean shouldAvoid;
}
