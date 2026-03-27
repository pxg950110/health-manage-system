package com.health.support.dictionary.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新字典条目请求 DTO
 */
@Data
public class UpdateDictionaryEntryRequest {

    @NotBlank(message = "条目名称不能为空")
    @Size(max = 256, message = "条目名称长度不能超过256")
    private String name;

    @Size(max = 128, message = "父条目代码长度不能超过128")
    private String parentCode;

    private Integer sortOrder;

    private Boolean isEnabled;

    private String attributes;
}
