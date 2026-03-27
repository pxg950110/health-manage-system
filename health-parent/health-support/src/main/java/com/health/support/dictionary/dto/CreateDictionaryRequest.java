package com.health.support.dictionary.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建字典请求 DTO
 */
@Data
public class CreateDictionaryRequest {

    @NotBlank(message = "字典代码不能为空")
    @Size(max = 64, message = "字典代码长度不能超过64")
    private String code;

    @NotBlank(message = "字典名称不能为空")
    @Size(max = 128, message = "字典名称长度不能超过128")
    private String name;

    @NotBlank(message = "字典类型不能为空")
    @Size(max = 32, message = "字典类型长度不能超过32")
    private String type;

    @Size(max = 2000, message = "描述长度不能超过2000")
    private String description;

    @Size(max = 64, message = "父字典代码长度不能超过64")
    private String parentCode;

    private Long tenantId;

    private String settings;
}
