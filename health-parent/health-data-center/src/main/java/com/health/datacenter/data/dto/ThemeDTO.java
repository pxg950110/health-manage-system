package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 主题设置DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThemeDTO {

    /**
     * 主题模式（light, dark, auto）
     */
    private String mode;

    /**
     * 主色调
     */
    private String primaryColor;

    /**
     * 字体大小
     */
    private String fontSize;

    /**
     * 语言
     */
    private String language;
}
