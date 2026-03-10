package com.health.datacenter.alert.dto;

import com.health.datacenter.alert.entity.Alert;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 按规则查询预警请求DTO
 *
 * @author Health System
 */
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

    // Getters and Setters

    public Long getRuleId() {
        return ruleId;
    }

    public void setRuleId(Long ruleId) {
        this.ruleId = ruleId;
    }

    public String getRuleCode() {
        return ruleCode;
    }

    public void setRuleCode(String ruleCode) {
        this.ruleCode = ruleCode;
    }

    public List<Alert.AlertType> getAlertTypes() {
        return alertTypes;
    }

    public void setAlertTypes(List<Alert.AlertType> alertTypes) {
        this.alertTypes = alertTypes;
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
}
