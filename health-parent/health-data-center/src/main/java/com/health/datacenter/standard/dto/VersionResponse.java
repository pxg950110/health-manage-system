package com.health.datacenter.standard.dto;

import com.health.datacenter.standard.entity.StandardLibraryVersion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 版本响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VersionResponse {
    private Long id;
    private String versionCode;
    private String versionName;
    private LocalDate releaseDate;
    private String description;
    private Integer dataCount;
    private StandardLibraryVersion.VersionStatus status;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private List<DataReleaseLogResponse> releaseLogs;

    /**
     * 发布记录响应
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DataReleaseLogResponse {
        private Long id;
        private String tableName;
        private String releaseType;
        private Integer recordCount;
        private String filePath;
        private Long fileSize;
        private String fileFormat;
        private String checksum;
        private LocalDateTime releasedAt;
        private String releasedBy;
    }
}
