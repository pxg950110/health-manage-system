package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 创建健康记录请求DTO
 */
@Data
public class CreateHealthRecordRequest {

    /**
     * 记录类型 (vital_signs, symptoms, lab_results, medication)
     */
    @NotBlank(message = "记录类型不能为空")
    private String recordType;

    /**
     * 记录日期（可选，默认为当前日期）
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate recordDate;

    /**
     * 标题
     */
    private String title;

    /**
     * 健康数据（JSON格式字符串）
     */
    @NotBlank(message = "健康数据不能为空")
    private String content;

    /**
     * 数据来源 (manual, ai_collected, device)
     */
    private String source = "manual";
}
