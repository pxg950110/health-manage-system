package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 告警偏好设置DTO
 * 用户配置如何接收告警通知
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertPreferenceDTO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 是否启用邮件通知
     */
    private Boolean emailEnabled;

    /**
     * 是否启用短信通知
     */
    private Boolean smsEnabled;

    /**
     * 是否启用推送通知
     */
    private Boolean pushEnabled;

    /**
     * 告警频率（all, daily, digest）
     */
    private String frequency;

    /**
     * 免打扰时段开始
     */
    private String quietHoursStart;

    /**
     * 免打扰时段结束
     */
    private String quietHoursEnd;
}
