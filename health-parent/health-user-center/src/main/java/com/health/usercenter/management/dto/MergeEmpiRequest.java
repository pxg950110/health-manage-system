package com.health.usercenter.management.dto;

public class MergeEmpiRequest {
    private Long masterEmpiId;
    private Long mergedEmpiId;
    private String mergeReason;

    public Long getMasterEmpiId() { return masterEmpiId; }
    public void setMasterEmpiId(Long masterEmpiId) { this.masterEmpiId = masterEmpiId; }
    public Long getMergedEmpiId() { return mergedEmpiId; }
    public void setMergedEmpiId(Long mergedEmpiId) { this.mergedEmpiId = mergedEmpiId; }
    public String getMergeReason() { return mergeReason; }
    public void setMergeReason(String mergeReason) { this.mergeReason = mergeReason; }
}

