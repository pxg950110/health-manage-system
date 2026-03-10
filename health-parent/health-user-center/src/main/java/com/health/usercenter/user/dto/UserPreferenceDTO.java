package com.health.usercenter.user.dto;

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
     * 偏好ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 偏好类型（theme, notification, privacy, system）
     */
    private String preferenceType;

    /**
     * 偏好数据（JSON格式）
     */
    private String preferenceData;

    /**
     * 创建时间
     */
    private String createdAt;

    /**
     * 更新时间
     */
    private String updatedAt;
}

