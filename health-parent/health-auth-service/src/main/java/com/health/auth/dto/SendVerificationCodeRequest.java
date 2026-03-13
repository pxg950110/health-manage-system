package com.health.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 发送验证码请求DTO
 */
@Data
public class SendVerificationCodeRequest {

    /**
     * 邮箱地址
     */
    @NotBlank(message = "邮箱地址不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 验证类型（register, reset_password）
     */
    @NotBlank(message = "验证类型不能为空")
    private String verificationType;

    /**
     * 验证目的（register, login）
     */
    private String purpose;
}
