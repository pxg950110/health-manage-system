package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class FollowUpRecordDTO {
    private String id;
    private String followUpId;
    private String empi;
    private String diseaseCode;

    // 基本信息
    private String followUpDate;
    private String followUpType;
    private String status;
    private String followUpBy;

    // 随访内容
    private String summary;
    private String chiefComplaint;
    private String medicationStatus;
    private List<String> lifestyleAssessment;
    private String adverseReactions;
    private String healthGuidance;

    // 指标记录
    private Map<String, FollowUpIndicatorValue> indicatorValues;

    // 下次随访
    private String nextFollowUpDate;
    private Boolean reminderEnabled;

    // 时间戳
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

@Data
class FollowUpIndicatorValue {
    private Object value;
    private String status;
}
