package com.health.usercenter.user.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新员工请求
 */
@Data
public class UpdateStaffRequest {

    private Long departmentId;

    @Size(max = 50, message = "职位长度不能超过50个字符")
    private String position;

    @Size(max = 50, message = "职称长度不能超过50个字符")
    private String title;

    @Size(max = 20, message = "电话长度不能超过20个字符")
    private String phone;

    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;

    private String gender;

    private Integer isActive;
}

