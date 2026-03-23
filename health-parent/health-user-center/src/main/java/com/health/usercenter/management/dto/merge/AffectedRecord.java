package com.health.usercenter.management.dto.merge;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 受影响的关联记录
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AffectedRecord {

    private String recordType; // visit, follow_up, health_record, etc.
    private String recordTypeName;
    private Long recordId;
    private String recordSummary;
    private LocalDateTime recordDate;
}
