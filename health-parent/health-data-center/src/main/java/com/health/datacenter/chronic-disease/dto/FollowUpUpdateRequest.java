package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class FollowUpUpdateRequest {
    private String diseaseCode;
    private String followUpDate;
    private String followUpType;
    private String status;
    private String followUpBy;
    private String summary;
    private String chiefComplaint;
    private String medicationStatus;
    private List<String> lifestyleAssessment;
    private String adverseReactions;
    private String healthGuidance;
    private Map<String, FollowUpIndicatorValue> indicatorValues;
    private String nextFollowUpDate;
    private Boolean reminderEnabled;
}
