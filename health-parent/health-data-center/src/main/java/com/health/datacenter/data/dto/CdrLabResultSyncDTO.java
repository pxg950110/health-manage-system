package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * CDR检验结果同步请求DTO
 * 用于同步单个检验项目的详细结果
 */
@Data
public class CdrLabResultSyncDTO {

    /**
     * 项目编码（标准编码，如LOINC编码）
     */
    @NotBlank(message = "项目编码不能为空")
    @Size(max = 50, message = "项目编码长度不能超过50")
    private String itemCode;

    /**
     * 项目名称
     */
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 200, message = "项目名称长度不能超过200")
    private String itemName;

    /**
     * 检验结果值
     */
    @Size(max = 500, message = "结果值长度不能超过500")
    private String resultValue;

    /**
     * 结果单位
     */
    @Size(max = 50, message = "结果单位长度不能超过50")
    private String resultUnit;

    /**
     * 参考范围下限
     */
    private String referenceMin;

    /**
     * 参考范围上限
     */
    private String referenceMax;

    /**
     * 参考范围描述（如：3.5-5.5，或 阴性）
     */
    @Size(max = 200, message = "参考范围长度不能超过200")
    private String referenceRange;

    /**
     * 异常标识（N-正常, H-偏高, L-偏低, HH-严重偏高, LL-严重偏低, +/--阳性/阴性）
     */
    @Size(max = 10, message = "异常标识长度不能超过10")
    private String abnormalFlag;

    /**
     * 异常指示符（↑↓等符号）
     */
    @Size(max = 10, message = "异常指示符长度不能超过10")
    private String abnormalIndicator;

    /**
     * 检验日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate testDate;

    /**
     * 危急值标识
     */
    private Boolean criticalValue = false;

    /**
     * 结果提示/备注
     */
    @Size(max = 500, message = "结果提示长度不能超过500")
    private String resultHint;

    /**
     * 检验方法
     */
    @Size(max = 100, message = "检验方法长度不能超过100")
    private String testMethod;

    /**
     * 结果状态（PRELIMINARY-初步, FINAL-最终, CORRECTED-已修正）
     */
    private String resultStatus = "FINAL";

    /**
     * 是否定量结果
     */
    private Boolean quantitative = true;

    /**
     * 扩展数据（JSON格式）
     */
    private String extension;
}
