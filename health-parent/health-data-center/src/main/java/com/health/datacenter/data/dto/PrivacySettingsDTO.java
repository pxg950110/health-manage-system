package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 隐私设置DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrivacySettingsDTO {

    /**
     * 数据共享设置（none, anonymous, aggregated）
     */
    private String dataSharing;

    /**
     * 是否允许数据分析
     */
    private Boolean analyticsEnabled;

    /**
     * 是否允许个性化推荐
     */
    private Boolean recommendationsEnabled;

    /**
     * 两步验证设置
     */
    private Boolean twoFactorAuthEnabled;

    /**
     * 生物识别启用
     */
    private Boolean biometricEnabled;
}
