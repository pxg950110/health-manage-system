package com.health.support.dictionary.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新字典请求 DTO
 */
@Data
public class UpdateDictionaryRequest {

    @NotBlank(message = "字典名称不能为空")
    @Size(max = 128, message = "字典名称长度不能超过128")
    private String name;

    @Size(max = 2000, message = "描述长度不能超过2000")
    private String description;

    private String status;

    private String settings;
}
