package com.health.alert.dto;

import com.health.alert.entity.Alert;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预警查询请求DTO
 */
@Data
public class AlertQueryRequest {

    private Long patientId;

    private List<Alert.AlertType> alertTypes;

    private List<Alert.AlertSeverity> severities;

    private List<Alert.AlertStatus> statuses;

    private Long ruleId;

    private Long handledBy;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String keyword;

    private Integer page = 0;

    private Integer size = 20;

    private String sortBy = "createdAt";

    private String sortDirection = "DESC";
}
