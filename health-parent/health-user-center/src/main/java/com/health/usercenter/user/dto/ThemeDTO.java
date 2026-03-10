package com.health.usercenter.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 主题设置DTO
 */
@Data
public class ThemeDTO {

    /**
     * 主题模式（light, dark, auto）
     */
    @NotBlank(message = "主题模式不能为空")
    @Pattern(regexp = "light|dark|auto", message = "主题模式必须是 light、dark 或 auto")
    private String mode;

    /**
     * 主色调（十六进制颜色代码）
     */
    private String primaryColor;

    /**
     * 字体大小（small, medium, large）
     */
    @Pattern(regexp = "small|medium|large", message = "字体大小必须是 small、medium 或 large")
    private String fontSize;
}

