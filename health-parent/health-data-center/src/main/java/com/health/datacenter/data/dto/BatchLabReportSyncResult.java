package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 批量检验报告同步结果 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchLabReportSyncResult {
    
    private Integer totalCount;
    
    private Integer successCount;
    
    private Integer failureCount;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private List<LabReportSyncResult> results;
    
    public static BatchLabReportSyncResult of(List<LabReportSyncResult> results) {
        int total = results.size();
        int success = (int) results.stream().filter(LabReportSyncResult::getSuccess).count();
        
        return BatchLabReportSyncResult.builder()
                .totalCount(total)
                .successCount(success)
                .failureCount(total - success)
                .startTime(results.isEmpty() ? null : results.get(0).getSyncTime())
                .endTime(results.isEmpty() ? null : results.get(results.size() - 1).getSyncTime())
                .results(results)
                .build();
    }
}
