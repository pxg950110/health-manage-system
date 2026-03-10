package com.health.support.metadata.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 创建元数据字段请求 DTO
 */
@Data
public class CreateMetadataFieldRequest {

    @NotNull(message = "表ID不能为空")
    private Long tableId;

    @NotBlank(message = "字段名称不能为空")
    @Size(max = 100, message = "字段名称长度不能超过100")
    private String fieldName;

    @NotBlank(message = "字段编码不能为空")
    @Size(max = 100, message = "字段编码长度不能超过100")
    private String fieldCode;

    @NotBlank(message = "字段类型不能为空")
    @Size(max = 50, message = "字段类型长度不能超过50")
    private String fieldType;

    @Size(max = 50, message = "数据库类型长度不能超过50")
    private String dbType;

    private Integer dbLength;

    private Integer decimalScale;

    private Boolean isNullable = true;

    private Boolean isPrimaryKey = false;

    private Boolean isUnique = false;

    @Size(max = 500, message = "默认值长度不能超过500")
    private String defaultValue;

    private String validationRule;

    private String displayConfig;

    @Size(max = 50, message = "输入类型长度不能超过50")
    private String inputType;

    @Size(max = 100, message = "字典类型长度不能超过100")
    private String dictType;

    private Integer sortOrder = 0;

    private Boolean isSystem = false;
}
