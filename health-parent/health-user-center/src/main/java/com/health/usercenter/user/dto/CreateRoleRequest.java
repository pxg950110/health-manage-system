package com.health.usercenter.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 创建角色请求DTO
 */
@Data
public class CreateRoleRequest {

    /**
     * 角色名称
     */
    @NotBlank(message = "角色名称不能为空")
    @Size(max = 50, message = "角色名称长度不能超过50个字符")
    private String name;

    /**
     * 角色编码
     */
    @NotBlank(message = "角色编码不能为空")
    @Size(max = 20, message = "角色编码长度不能超过20个字符")
    @Pattern(regexp = "^[A-Z0-9_]+$", message = "角色编码只能包含大写字母和数字")
    private String code;

    /**
     * 角色描述
     */
    private String description;
}

