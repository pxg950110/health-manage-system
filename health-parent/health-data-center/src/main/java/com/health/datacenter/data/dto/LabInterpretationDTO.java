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
 * 检验报告解读结果DTO
 * 包含检验报告的智能解读信息、异常分析、健康建议等
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabInterpretationDTO {

    /**
     * 报告号
     */
    private String reportNo;

    /**
     * 报告ID
     */
    private String reportId;

    /**
     * 患者ID
     */
    private String patientId;

    /**
     * 检验类型
     */
    private String examType;

    /**
     * 检验类型名称
     */
    private String examTypeName;

    /**
     * 报告日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate reportDate;

    /**
     * 解读摘要
     */
    private String summary;

    /**
     * 总体评估（NORMAL-正常, ABNORMAL-异常, CRITICAL-危急）
     */
    private String overallAssessment;

    /**
     * 总体评估描述
     */
    private String overallAssessmentDesc;

    /**
     * 正常项目数量
     */
    private Integer normalCount;

    /**
     * 异常项目数量
     */
    private Integer abnormalCount;

    /**
     * 危急值数量
     */
    private Integer criticalCount;

    /**
     * 检验项目分析列表
     */
    private List<LabItemAnalysisDTO> itemAnalyses;

    /**
     * 趋势分析列表
     */
    private List<LabTrendAnalysisDTO> trendAnalyses;

    /**
     * 健康建议列表
     */
    private List<HealthAdviceDTO> healthAdvices;

    /**
     * 风险提示
     */
    private List<String> riskWarnings;

    /**
     * 建议复查项目
     */
    private List<String> recommendedRecheckItems;

    /**
     * 建议就诊科室
     */
    private List<String> recommendedDepartments;

    /**
     * 是否需要立即就医
     */
    private Boolean needImmediateAttention;

    /**
     * 解读生成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime generatedAt;

    /**
     * 解读版本
     */
    private String version;
}
