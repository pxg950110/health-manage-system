package com.health.alert.dto;

import com.health.alert.entity.Alert;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 按规则查询预警请求DTO
 *
 * @author Health System
 */
@Data
public class AlertQueryByRuleRequest {

    /**
     * 规则ID
     */
    private Long ruleId;

    /**
     * 规则代码
     */
    private String ruleCode;

    /**
     * 预警类型列表
     */
    private List<Alert.AlertType> alertTypes;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 页码
     */
    private Integer page = 0;

    /**
     * 每页数量
     */
    private Integer size = 20;
}
