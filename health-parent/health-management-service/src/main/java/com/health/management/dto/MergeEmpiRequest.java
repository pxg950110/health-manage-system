package com.health.management.dto;

import lombok.Data;

@Data
public class MergeEmpiRequest {
    private Long masterEmpiId;
    private Long mergedEmpiId;
    private String mergeReason;
}
