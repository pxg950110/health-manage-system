package com.health.usercenter.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建权限请求DTO
 */
@Data
public class CreatePermissionRequest {

    /**
     * 权限名称
     */
    @NotBlank(message = "权限名称不能为空")
    private String name;

    /**
     * 权限编码（唯一标识，如 user:read, user:write）
     */
    @NotBlank(message = "权限编码不能为空")
    private String code;

    /**
     * 资源类型（menu, button, api）
     */
    @NotBlank(message = "资源类型不能为空")
    private String resourceType;

    /**
     * 资源路径（如 /api/user/**）
     */
    private String resourcePath;

    /**
     * 权限描述
     */
    private String description;

    /**
     * 父权限ID
     */
    private Long parentId;

    /**
     * 排序号
     */
    private Integer sortOrder;
}

