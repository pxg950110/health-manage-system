package com.health.datacenter.alert.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 预警统计VO
 */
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

    // Getters and Setters

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public Long getPending() {
        return pending;
    }

    public void setPending(Long pending) {
        this.pending = pending;
    }

    public Long getProcessing() {
        return processing;
    }

    public void setProcessing(Long processing) {
        this.processing = processing;
    }

    public Long getResolved() {
        return resolved;
    }

    public void setResolved(Long resolved) {
        this.resolved = resolved;
    }

    public Long getCritical() {
        return critical;
    }

    public void setCritical(Long critical) {
        this.critical = critical;
    }

    public Long getHigh() {
        return high;
    }

    public void setHigh(Long high) {
        this.high = high;
    }

    public Long getMedium() {
        return medium;
    }

    public void setMedium(Long medium) {
        this.medium = medium;
    }

    public Long getLow() {
        return low;
    }

    public void setLow(Long low) {
        this.low = low;
    }

    public Map<String, Long> getByType() {
        return byType;
    }

    public void setByType(Map<String, Long> byType) {
        this.byType = byType;
    }

    public Map<String, Long> getByPatient() {
        return byPatient;
    }

    public void setByPatient(Map<String, Long> byPatient) {
        this.byPatient = byPatient;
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
}
