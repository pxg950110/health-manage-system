package com.health.support.dictionary.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建字典条目请求 DTO
 */
@Data
public class CreateDictionaryEntryRequest {

    @NotBlank(message = "字典代码不能为空")
    @Size(max = 64, message = "字典代码长度不能超过64")
    private String dictionaryCode;

    @NotBlank(message = "条目代码不能为空")
    @Size(max = 128, message = "条目代码长度不能超过128")
    private String code;

    @NotBlank(message = "条目名称不能为空")
    @Size(max = 256, message = "条目名称长度不能超过256")
    private String name;

    @Size(max = 128, message = "父条目代码长度不能超过128")
    private String parentCode;

    private Integer sortOrder = 0;

    private Boolean isEnabled = true;

    private Boolean isStandard = false;

    private String attributes;

    private Long tenantId;
}
