package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * CDR检验报告响应DTO
 * 用于返回检验报告的详细信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CdrLabReportResponseDTO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 报告ID（业务唯一标识）
     */
    private String reportId;

    /**
     * 患者ID
     */
    private String patientId;

    /**
     * 申请ID
     */
    private String orderId;

    /**
     * 报告号
     */
    private String reportNo;

    /**
     * 报告日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate reportDate;

    /**
     * 检验类型
     */
    private String examType;

    /**
     * 检验类型名称
     */
    private String examTypeName;

    /**
     * 标本类型
     */
    private String specimenType;

    /**
     * 标本类型名称
     */
    private String specimenTypeName;

    /**
     * 报告状态
     */
    private String reportStatus;

    /**
     * 报告状态描述
     */
    private String reportStatusDesc;

    /**
     * 审核医生编码
     */
    private String reviewDoctorCode;

    /**
     * 审核医生姓名
     */
    private String reviewDoctorName;

    /**
     * 审核时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reviewTime;

    /**
     * 申请科室编码
     */
    private String deptCode;

    /**
     * 申请科室名称
     */
    private String deptName;

    /**
     * 申请医生编码
     */
    private String doctorCode;

    /**
     * 申请医生姓名
     */
    private String doctorName;

    /**
     * 诊断信息
     */
    private String diagnosis;

    /**
     * 临床印象
     */
    private String clinicalImpression;

    /**
     * 结果项总数
     */
    private Integer totalResultCount;

    /**
     * 异常结果数
     */
    private Integer abnormalResultCount;

    /**
     * 危急值数量
     */
    private Integer criticalValueCount;

    /**
     * 检验结果项列表
     */
    private List<CdrLabResultResponseDTO> results;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    /**
     * 检验结果项响应DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CdrLabResultResponseDTO {

        /**
         * 主键ID
         */
        private Long id;

        /**
         * 结果ID（业务唯一标识）
         */
        private String resultId;

        /**
         * 报告ID
         */
        private String reportId;

        /**
         * 患者ID
         */
        private String patientId;

        /**
         * 项目编码
         */
        private String itemCode;

        /**
         * 项目名称
         */
        private String itemName;

        /**
         * 结果值
         */
        private String resultValue;

        /**
         * 结果单位
         */
        private String resultUnit;

        /**
         * 参考范围
         */
        private String referenceRange;

        /**
         * 参考范围下限
         */
        private String referenceMin;

        /**
         * 参考范围上限
         */
        private String referenceMax;

        /**
         * 异常标识
         */
        private String abnormalFlag;

        /**
         * 异常标识描述
         */
        private String abnormalFlagDesc;

        /**
         * 异常指示符
         */
        private String abnormalIndicator;

        /**
         * 是否异常
         */
        private Boolean isAbnormal;

        /**
         * 是否危急值
         */
        private Boolean isCritical;

        /**
         * 检验日期
         */
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate testDate;

        /**
         * 结果提示
         */
        private String resultHint;

        /**
         * 检验方法
         */
        private String testMethod;

        /**
         * 结果状态
         */
        private String resultStatus;

        /**
         * 是否定量结果
         */
        private Boolean quantitative;

        /**
         * 创建时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createdAt;
    }
}
