package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通知设置DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationSettingsDTO {

    /**
     * 启用邮件通知
     */
    private Boolean emailEnabled;

    /**
     * 启用短信通知
     */
    private Boolean smsEnabled;

    /**
     * 启用推送通知
     */
    private Boolean pushEnabled;

    /**
     * 通知频率（realtime, hourly, daily, weekly）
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
