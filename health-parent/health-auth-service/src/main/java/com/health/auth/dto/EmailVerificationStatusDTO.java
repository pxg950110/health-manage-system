package com.health.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 邮箱验证状态DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailVerificationStatusDTO {

    /**
     * 是否可以发送（受频率限制）
     */
    private Boolean canSend;

    /**
     * 下次可发送时间
     */
    private LocalDateTime nextAttemptTime;

    /**
     * 验证状态描述
     */
    private String message;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
