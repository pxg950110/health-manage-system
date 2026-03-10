package com.health.datacenter.alert.vo;

import com.health.datacenter.alert.entity.AlertHandling;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预警处理记录VO
 */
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
