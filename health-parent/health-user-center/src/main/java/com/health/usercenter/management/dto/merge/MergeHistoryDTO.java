package com.health.usercenter.management.dto.merge;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 合并历史DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MergeHistoryDTO {

    private Long id;
    private Long masterPatientId;
    private String masterPatientName;
    private List<Long> mergedPatientIds;
    private List<String> mergedPatientNames;
    private String mergeReason;
    private MergeStrategy strategy;
    private String mergedBy;
    private LocalDateTime mergedAt;
    private Boolean canRollback;
    private LocalDateTime rollbackDeadline;
}
