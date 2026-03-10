package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 异常告警DTO
 * 表示检测到的健康数据异常告警
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnomalyAlertDTO {

    /**
     * 告警ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 告警类型（high, low, abnormal, missing）
     */
    private String alertType;

    /**
     * 数据类型
     */
    private String dataType;

    /**
     * 指标名称
     */
    private String metricName;

    /**
     * 检测到的值
     */
    private String detectedValue;

    /**
     * 正常范围（最小值）
     */
    private String normalMin;

    /**
     * 正常范围（最大值）
     */
    private String normalMax;

    /**
     * 严重程度（info, warning, critical）
     */
    private String severity;

    /**
     * 告警消息
     */
    private String message;

    /**
     * 是否已读
     */
    private Boolean isRead;

    /**
     * 是否已处理
     */
    private Boolean isResolved;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 解决时间
     */
    private LocalDateTime resolvedAt;
}
