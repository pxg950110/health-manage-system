package com.health.usercenter.management.dto.specialdisease;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 评估结果DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "评估结果")
public class EvaluationResultDTO {

    @Schema(description = "是否匹配")
    private Boolean matched;

    @Schema(description = "匹配的纳入标准结果")
    private List<CriteriaMatchResult> inclusionResults;

    @Schema(description = "匹配的排除标准结果")
    private List<CriteriaMatchResult> exclusionResults;

    @Schema(description = "建议")
    private String recommendation;

    /**
     * 标准匹配结果
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "标准匹配结果")
    public static class CriteriaMatchResult {
        @Schema(description = "标准编码")
        private String criteriaCode;

        @Schema(description = "标准名称")
        private String criteriaName;

        @Schema(description = "是否匹配")
        private Boolean matched;

        @Schema(description = "原因说明")
        private String reason;
    }
}
