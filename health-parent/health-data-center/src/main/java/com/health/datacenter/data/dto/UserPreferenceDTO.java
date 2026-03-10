package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户偏好设置DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPreferenceDTO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 主题设置
     */
    private ThemeDTO theme;

    /**
     * 通知设置
     */
    private NotificationSettingsDTO notificationSettings;

    /**
     * 隐私设置
     */
    private PrivacySettingsDTO privacySettings;

    /**
     * 系统设置
     */
    private SystemSettingsDTO systemSettings;
}
