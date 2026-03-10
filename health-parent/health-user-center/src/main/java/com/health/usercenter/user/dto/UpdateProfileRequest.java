package com.health.usercenter.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新用户资料请求DTO
 */
@Data
public class UpdateProfileRequest {

    /**
     * 邮箱
     */
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 用户偏好设置（JSON格式字符串）
     */
    private String preferences;
}

