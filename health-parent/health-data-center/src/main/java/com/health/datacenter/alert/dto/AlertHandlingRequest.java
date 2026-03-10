package com.health.datacenter.alert.dto;

import com.health.datacenter.alert.entity.AlertHandling;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预警处理请求DTO
 */
public class AlertHandlingRequest {

    @NotNull(message = "预警ID不能为空")
    private Long alertId;

    @NotNull(message = "处理类型不能为空")
    private AlertHandling.HandlingType handlingType;

    @NotBlank(message = "处理内容不能为空")
    private String handlingContent;

    private String resultNotes;

    private Boolean isPatientContacted;

    private String patientResponse;

    private LocalDateTime nextFollowUp;

    // Getters and Setters

    public Long getAlertId() {
        return alertId;
    }

    public void setAlertId(Long alertId) {
        this.alertId = alertId;
    }

    public AlertHandling.HandlingType getHandlingType() {
        return handlingType;
    }

    public void setHandlingType(AlertHandling.HandlingType handlingType) {
        this.handlingType = handlingType;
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
}
