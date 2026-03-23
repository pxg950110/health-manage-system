package com.health.usercenter.management.dto.specialdisease;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新诊断标准请求
 */
@Data
@Schema(description = "更新诊断标准请求")
public class UpdateDiagnosticCriteriaRequest {

    @Size(max = 100, message = "标准名称长度不能超过100个字符")
    @Schema(description = "标准名称")
    private String criteriaName;

    @Schema(description = "标准类型(inclusion/exclusion/screening)")
    private String criteriaType;

    @Schema(description = "标准描述")
    private String description;

    @Schema(description = "条件配置(JSON格式)")
    private String conditions;

    @Schema(description = "优先级(数值越小优先级越高)")
    private Integer priority;

    @Schema(description = "是否必须满足")
    private Boolean isRequired;

    @Schema(description = "状态(active/inactive)")
    private String status;
}
