package com.health.alert.vo;

import com.health.alert.entity.AlertHandling;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预警处理记录VO
 */
@Data
public class AlertHandlingVO {

    private Long id;

    private Long alertId;

    private Long handledBy;

    private String handlerName;

    private AlertHandling.HandlingType handlingType;

    private String handlingTypeName;

    private String handlingContent;

    private String resultNotes;

    private String statusFrom;

    private String statusTo;

    private Boolean isPatientContacted;

    private String patientResponse;

    private LocalDateTime nextFollowUp;

    private LocalDateTime handlingTime;
}
