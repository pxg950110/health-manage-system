package com.health.alert.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 预警统计VO
 */
@Data
public class AlertStatisticsVO {

    private Long total;

    private Long pending;

    private Long processing;

    private Long resolved;

    private Long critical;

    private Long high;

    private Long medium;

    private Long low;

    private Map<String, Long> byType;

    private Map<String, Long> byPatient;

    private LocalDateTime startTime;

    private LocalDateTime endTime;
}
