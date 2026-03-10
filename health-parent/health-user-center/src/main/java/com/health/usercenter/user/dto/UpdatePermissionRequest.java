package com.health.usercenter.user.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新权限请求DTO
 */
@Data
public class UpdatePermissionRequest {

    /**
     * 权限名称
     */
    @Size(max = 100, message = "权限名称长度不能超过100个字符")
    private String name;

    /**
     * 权限描述
     */
    @Size(max = 500, message = "权限描述长度不能超过500个字符")
    private String description;

    /**
     * 排序号
     */
    private Integer sortOrder;
}

