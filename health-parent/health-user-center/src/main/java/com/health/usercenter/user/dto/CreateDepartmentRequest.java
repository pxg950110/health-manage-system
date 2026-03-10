package com.health.usercenter.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建科室请求
 */
@Data
public class CreateDepartmentRequest {

    @NotBlank(message = "科室名称不能为空")
    @Size(max = 100, message = "科室名称长度不能超过100个字符")
    private String name;

    @NotBlank(message = "科室编码不能为空")
    @Size(max = 50, message = "科室编码长度不能超过50个字符")
    private String code;

    private Long parentId;

    private String type;

    @Size(max = 500, message = "描述长度不能超过500个字符")
    private String description;

    private Integer sortOrder;

    private Integer isEnabled;
}

