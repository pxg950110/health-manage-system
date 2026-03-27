package com.health.support.dictionary.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发布版本请求 DTO
 */
@Data
public class PublishVersionRequest {

    /**
     * 版本号（可选，不填则自动生成）
     */
    @Size(max = 32, message = "版本号长度不能超过32")
    private String version;

    /**
     * 变更说明
     */
    @Size(max = 2000, message = "变更说明长度不能超过2000")
    private String changeLog;
}
