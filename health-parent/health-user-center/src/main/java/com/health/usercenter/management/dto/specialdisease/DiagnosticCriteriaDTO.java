package com.health.usercenter.management.dto.specialdisease;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 诊断标准DTO
 */
@Data
@Schema(description = "诊断标准DTO")
public class DiagnosticCriteriaDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联的专病类型ID")
    private Long diseaseTypeId;

    @Schema(description = "专病类型名称")
    private String diseaseTypeName;

    @Schema(description = "标准编码")
    private String criteriaCode;

    @Schema(description = "标准名称")
    private String criteriaName;

    @Schema(description = "标准类型(inclusion/exclusion/screening)")
    private String criteriaType;

    @Schema(description = "标准描述")
    private String description;

    @Schema(description = "条件配置(JSON格式)")
    private String conditions;

    @Schema(description = "优先级")
    private Integer priority;

    @Schema(description = "是否必须满足")
    private Boolean isRequired;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
