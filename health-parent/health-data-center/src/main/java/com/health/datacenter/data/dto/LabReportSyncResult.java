package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 检验报告同步结果 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabReportSyncResult {
    
    private Boolean success;
    
    private String message;
    
    private Long reportId;
    
    private String reportType;
    
    private LocalDateTime syncTime;
    
    private String errorDetails;
    
    public static LabReportSyncResult success(Long reportId, String reportType) {
        return LabReportSyncResult.builder()
                .success(true)
                .message("同步成功")
                .reportId(reportId)
                .reportType(reportType)
                .syncTime(LocalDateTime.now())
                .build();
    }
    
    public static LabReportSyncResult failure(Long reportId, String errorDetails) {
        return LabReportSyncResult.builder()
                .success(false)
                .message("同步失败")
                .reportId(reportId)
                .errorDetails(errorDetails)
                .syncTime(LocalDateTime.now())
                .build();
    }
    
    public LocalDateTime getSyncTime() {
        return this.syncTime;
    }
}
