package com.health.alert.dto;

import com.health.alert.entity.Alert;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 预警规则数据传输对象
 *
 * @author Health System
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertRuleDTO {

    /**
     * 规则ID
     */
    private Long id;

    /**
     * 规则名称
     */
    private String name;

    /**
     * 规则代码
     */
    private String ruleCode;

    /**
     * 规则类型
     */
    private Alert.AlertType ruleType;

    /**
     * 规则类型名称
     */
    private String ruleTypeName;

    /**
     * 规则描述
     */
    private String description;

    /**
     * 规则条件(JSON格式)
     */
    private String conditions;

    /**
     * 触发的严重程度
     */
    private Alert.AlertSeverity severity;

    /**
     * 是否启用
     */
    private Boolean isActive;

    /**
     * 优先级
     */
    private Integer priority;

    /**
     * 冷却时间(秒)
     */
    private Integer cooldownSeconds;

    /**
     * 通知渠道(JSON数组)
     */
    private String notificationChannels;

    /**
     * 创建人ID
     */
    private Long createdBy;

    /**
     * 创建人姓名
     */
    private String createdByName;

    /**
     * 更新人ID
     */
    private Long updatedBy;

    /**
     * 更新人姓名
     */
    private String updatedByName;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
