package com.health.datacenter.standard.dto;

import com.health.datacenter.standard.entity.StandardLibraryVersion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 版本创建请求
 */
@Data
public class VersionRequest {
    /**
     * 版本编码
     */
    @NotBlank(message = "版本编码不能为空")
    private String versionCode;

    /**
     * 版本名称
     */
    private String versionName;

    /**
     * 发布日期
     */
    @NotNull(message = "发布日期不能为空")
    private LocalDate releaseDate;

    /**
     * 版本说明
     */
    private String description;

    /**
     * 状态
     */
    private StandardLibraryVersion.VersionStatus status = StandardLibraryVersion.VersionStatus.DRAFT;
}
