package com.health.support.metadata.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 创建元数据关联关系请求 DTO
 */
@Data
public class CreateMetadataRelationRequest {

    @NotBlank(message = "关联名称不能为空")
    @Size(max = 100, message = "关联名称长度不能超过100")
    private String relationName;

    @NotBlank(message = "关联编码不能为空")
    @Size(max = 100, message = "关联编码长度不能超过100")
    private String relationCode;

    @NotBlank(message = "关联类型不能为空")
    @Size(max = 20, message = "关联类型长度不能超过20")
    private String relationType;

    @NotNull(message = "源表ID不能为空")
    private Long sourceTableId;

    private Long sourceFieldId;

    @NotNull(message = "目标表ID不能为空")
    private Long targetTableId;

    private Long targetFieldId;

    private Long joinTableId;

    @Size(max = 20, message = "级联类型长度不能超过20")
    private String cascadeType;

    @Size(max = 20, message = "抓取类型长度不能超过20")
    private String fetchType = "lazy";

    private Boolean isBidirectional = false;

    @Size(max = 100, message = "映射字段长度不能超过100")
    private String mappedByField;

    private String description;

    private Boolean isActive = true;
}
