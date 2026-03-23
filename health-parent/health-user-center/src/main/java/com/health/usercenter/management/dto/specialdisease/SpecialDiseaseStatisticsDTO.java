package com.health.usercenter.management.dto.specialdisease;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 专病统计DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "专病统计DTO")
public class SpecialDiseaseStatisticsDTO {

    @Schema(description = "专病类型总数")
    private Long totalTypes;

    @Schema(description = "激活的专病类型数")
    private Long activeTypes;

    @Schema(description = "专病档案总数")
    private Long totalRecords;

    @Schema(description = "激活的档案数")
    private Long activeRecords;

    @Schema(description = "活跃患者数")
    private Long activePatients;

    @Schema(description = "状态分布")
    private Map<String, Long> statusDistribution;

    @Schema(description = "分类分布")
    private Map<String, Long> categoryDistribution;

    @Schema(description = "按专病类型统计")
    private List<DiseaseTypeStatistics> byType;

    /**
     * 专病类型统计
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "专病类型统计")
    public static class DiseaseTypeStatistics {
        @Schema(description = "专病类型ID")
        private Long diseaseTypeId;

        @Schema(description = "专病编码")
        private String diseaseCode;

        @Schema(description = "专病名称")
        private String diseaseName;

        @Schema(description = "档案数量")
        private Long recordCount;

        @Schema(description = "激活数量")
        private Long activeCount;

        @Schema(description = "高危数量")
        private Long highRiskCount;
    }
}
