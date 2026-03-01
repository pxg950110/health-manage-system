package com.health.alert.dto;

import com.health.alert.entity.Alert;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 预警数据传输对象
 *
 * @author Health System
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertDTO {

    /**
     * 预警ID
     */
    private Long id;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 预警类型
     */
    private Alert.AlertType alertType;

    /**
     * 预警类型名称
     */
    private String alertTypeName;

    /**
     * 预警严重程度
     */
    private Alert.AlertSeverity severity;

    /**
     * 预警状态
     */
    private Alert.AlertStatus status;

    /**
     * 预警标题
     */
    private String title;

    /**
     * 预警描述
     */
    private String description;

    /**
     * 健康数据(JSON格式)
     */
    private String healthData;

    /**
     * 当前值
     */
    private Double currentValue;

    /**
     * 参考范围
     */
    private String referenceRange;

    /**
     * 触发的规则ID
     */
    private Long ruleId;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 风险等级(1-5)
     */
    private Integer riskLevel;

    /**
     * 处理人ID
     */
    private Long handledBy;

    /**
     * 处理人姓名
     */
    private String handlerName;

    /**
     * 处理时间
     */
    private LocalDateTime handledAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
