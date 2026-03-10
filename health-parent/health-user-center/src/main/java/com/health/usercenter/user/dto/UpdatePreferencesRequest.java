package com.health.usercenter.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 更新用户偏好请求DTO
 */
@Data
public class UpdatePreferencesRequest {

    /**
     * 用户偏好设置（JSON格式字符串）
     * 例如: {"language":"zh-CN","theme":"light","notifications":true}
     */
    @NotBlank(message = "偏好设置不能为空")
    private String preferences;
}

