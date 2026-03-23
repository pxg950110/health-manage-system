package com.health.usercenter.management.dto.specialdisease;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建诊断标准请求
 */
@Data
@Schema(description = "创建诊断标准请求")
public class CreateDiagnosticCriteriaRequest {

    @NotNull(message = "专病类型ID不能为空")
    @Schema(description = "专病类型ID", required = true)
    private Long diseaseTypeId;

    @NotBlank(message = "标准编码不能为空")
    @Size(max = 50, message = "标准编码长度不能超过50个字符")
    @Schema(description = "标准编码", required = true)
    private String criteriaCode;

    @NotBlank(message = "标准名称不能为空")
    @Size(max = 100, message = "标准名称长度不能超过100个字符")
    @Schema(description = "标准名称", required = true)
    private String criteriaName;

    @NotBlank(message = "标准类型不能为空")
    @Schema(description = "标准类型(inclusion/exclusion/screening)", required = true)
    private String criteriaType;

    @Schema(description = "标准描述")
    private String description;

    @NotBlank(message = "条件配置不能为空")
    @Schema(description = "条件配置(JSON格式)", required = true)
    private String conditions;

    @Schema(description = "优先级(数值越小优先级越高)")
    private Integer priority = 0;

    @Schema(description = "是否必须满足")
    private Boolean isRequired = false;
}
