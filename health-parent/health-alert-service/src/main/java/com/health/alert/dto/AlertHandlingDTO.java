package com.health.alert.dto;

import com.health.alert.entity.AlertHandling;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 预警处理记录数据传输对象
 *
 * @author Health System
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertHandlingDTO {

    /**
     * 处理记录ID
     */
    private Long id;

    /**
     * 预警ID
     */
    private Long alertId;

    /**
     * 处理人ID
     */
    private Long handledBy;

    /**
     * 处理人姓名
     */
    private String handlerName;

    /**
     * 处理类型
     */
    private AlertHandling.HandlingType handlingType;

    /**
     * 处理类型名称
     */
    private String handlingTypeName;

    /**
     * 处理内容
     */
    private String handlingContent;

    /**
     * 处理结果说明
     */
    private String resultNotes;

    /**
     * 状态变更前
     */
    private String statusFrom;

    /**
     * 状态变更后
     */
    private String statusTo;

    /**
     * 是否已联系患者
     */
    private Boolean isPatientContacted;

    /**
     * 患者响应
     */
    private String patientResponse;

    /**
     * 下次跟进时间
     */
    private LocalDateTime nextFollowUp;

    /**
     * 处理时间
     */
    private LocalDateTime handlingTime;
}
