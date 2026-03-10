package com.health.datacenter.alert.dto;

import com.health.datacenter.alert.entity.Alert;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预警查询请求DTO
 */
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

    // Getters and Setters

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public List<Alert.AlertType> getAlertTypes() {
        return alertTypes;
    }

    public void setAlertTypes(List<Alert.AlertType> alertTypes) {
        this.alertTypes = alertTypes;
    }

    public List<Alert.AlertSeverity> getSeverities() {
        return severities;
    }

    public void setSeverities(List<Alert.AlertSeverity> severities) {
        this.severities = severities;
    }

    public List<Alert.AlertStatus> getStatuses() {
        return statuses;
    }

    public void setStatuses(List<Alert.AlertStatus> statuses) {
        this.statuses = statuses;
    }

    public Long getRuleId() {
        return ruleId;
    }

    public void setRuleId(Long ruleId) {
        this.ruleId = ruleId;
    }

    public Long getHandledBy() {
        return handledBy;
    }

    public void setHandledBy(Long handledBy) {
        this.handledBy = handledBy;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortDirection() {
        return sortDirection;
    }

    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
    }
}
