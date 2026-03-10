package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 检验报告解读请求DTO
 * 用于提交检验报告进行智能解读
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabReportInterpretRequest {

    /**
     * 报告号
     */
    @NotBlank(message = "报告号不能为空")
    private String reportNo;

    /**
     * 患者ID
     */
    @NotBlank(message = "患者ID不能为空")
    private String patientId;

    /**
     * 患者年龄
     */
    private Integer age;

    /**
     * 患者性别（M-男, F-女）
     */
    private String gender;

    /**
     * 检验类型
     */
    private String examType;

    /**
     * 报告日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate reportDate;

    /**
     * 是否包含趋势分析
     */
    private Boolean includeTrendAnalysis;

    /**
     * 趋势分析时间跨度（月）
     */
    private Integer trendAnalysisMonths;

    /**
     * 是否生成健康建议
     */
    private Boolean generateHealthAdvice;

    /**
     * 检验结果项列表（用于直接解读）
     */
    private java.util.List<LabResultItemForInterpret> resultItems;

    /**
     * 检验结果项
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LabResultItemForInterpret {

        /**
         * 项目编码
         */
        @NotBlank(message = "项目编码不能为空")
        private String itemCode;

        /**
         * 项目名称
         */
        private String itemName;

        /**
         * 结果值
         */
        @NotBlank(message = "结果值不能为空")
        private String resultValue;

        /**
         * 单位
         */
        private String unit;

        /**
         * 参考范围
         */
        private String referenceRange;
    }
}
