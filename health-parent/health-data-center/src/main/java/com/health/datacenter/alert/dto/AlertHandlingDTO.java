package com.health.datacenter.alert.dto;

import com.health.datacenter.alert.entity.AlertHandling;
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

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAlertId() {
        return alertId;
    }

    public void setAlertId(Long alertId) {
        this.alertId = alertId;
    }

    public Long getHandledBy() {
        return handledBy;
    }

    public void setHandledBy(Long handledBy) {
        this.handledBy = handledBy;
    }

    public String getHandlerName() {
        return handlerName;
    }

    public void setHandlerName(String handlerName) {
        this.handlerName = handlerName;
    }

    public AlertHandling.HandlingType getHandlingType() {
        return handlingType;
    }

    public void setHandlingType(AlertHandling.HandlingType handlingType) {
        this.handlingType = handlingType;
    }

    public String getHandlingTypeName() {
        return handlingTypeName;
    }

    public void setHandlingTypeName(String handlingTypeName) {
        this.handlingTypeName = handlingTypeName;
    }

    public String getHandlingContent() {
        return handlingContent;
    }

    public void setHandlingContent(String handlingContent) {
        this.handlingContent = handlingContent;
    }

    public String getResultNotes() {
        return resultNotes;
    }

    public void setResultNotes(String resultNotes) {
        this.resultNotes = resultNotes;
    }

    public String getStatusFrom() {
        return statusFrom;
    }

    public void setStatusFrom(String statusFrom) {
        this.statusFrom = statusFrom;
    }

    public String getStatusTo() {
        return statusTo;
    }

    public void setStatusTo(String statusTo) {
        this.statusTo = statusTo;
    }

    public Boolean getIsPatientContacted() {
        return isPatientContacted;
    }

    public void setIsPatientContacted(Boolean isPatientContacted) {
        this.isPatientContacted = isPatientContacted;
    }

    public String getPatientResponse() {
        return patientResponse;
    }

    public void setPatientResponse(String patientResponse) {
        this.patientResponse = patientResponse;
    }

    public LocalDateTime getNextFollowUp() {
        return nextFollowUp;
    }

    public void setNextFollowUp(LocalDateTime nextFollowUp) {
        this.nextFollowUp = nextFollowUp;
    }

    public LocalDateTime getHandlingTime() {
        return handlingTime;
    }

    public void setHandlingTime(LocalDateTime handlingTime) {
        this.handlingTime = handlingTime;
    }
}
