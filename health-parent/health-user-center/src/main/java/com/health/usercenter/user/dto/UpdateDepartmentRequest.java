package com.health.usercenter.user.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新科室请求
 */
@Data
public class UpdateDepartmentRequest {

    @Size(max = 100, message = "科室名称长度不能超过100个字符")
    private String name;

    private Long parentId;

    private String type;

    @Size(max = 500, message = "描述长度不能超过500个字符")
    private String description;

    private Integer sortOrder;

    private Integer isEnabled;
}

