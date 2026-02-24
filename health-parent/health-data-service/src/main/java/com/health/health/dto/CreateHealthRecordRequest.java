package com.health.health.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 创建健康记录请求DTO
 */
@Data
public class CreateHealthRecordRequest {

    /**
     * 数据类型 (vital_signs, symptoms, lab_results, medication)
     */
    @NotBlank(message = "数据类型不能为空")
    private String dataType;

    /**
     * 健康数据（JSON格式字符串）
     */
    @NotBlank(message = "健康数据不能为空")
    private String data;

    /**
     * 数据来源 (manual, ai_collected, device)
     */
    private String source = "manual";

    /**
     * 记录时间（可选，默认为当前时间）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime recordedAt;
}
