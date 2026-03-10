package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 检验项目分析DTO
 * 对单个检验项目进行详细分析，包括异常程度、临床意义等
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabItemAnalysisDTO {

    /**
     * 项目编码
     */
    private String itemCode;

    /**
     * 项目名称
     */
    private String itemName;

    /**
     * 项目分类（BLOOD_ROUTINE-血常规, BIOCHEMISTRY-生化, COAGULATION-凝血, URINE-尿常规等）
     */
    private String category;

    /**
     * 项目分类名称
     */
    private String categoryName;

    /**
     * 检验值
     */
    private String resultValue;

    /**
     * 数值结果（用于计算）
     */
    private BigDecimal numericValue;

    /**
     * 单位
     */
    private String unit;

    /**
     * 参考范围
     */
    private String referenceRange;

    /**
     * 参考范围下限
     */
    private BigDecimal referenceMin;

    /**
     * 参考范围上限
     */
    private BigDecimal referenceMax;

    /**
     * 是否异常
     */
    private Boolean isAbnormal;

    /**
     * 异常标识（H-偏高, L-偏低, HH-严重偏高, LL-严重偏低, N-正常）
     */
    private String abnormalFlag;

    /**
     * 异常程度（MILD-轻度, MODERATE-中度, SEVERE-重度）
     */
    private String abnormalSeverity;

    /**
     * 异常程度描述
     */
    private String abnormalSeverityDesc;

    /**
     * 偏离程度百分比
     */
    private BigDecimal deviationPercent;

    /**
     * 临床意义
     */
    private String clinicalSignificance;

    /**
     * 可能原因列表
     */
    private List<String> possibleCauses;

    /**
     * 建议措施
     */
    private String recommendation;

    /**
     * 相关疾病提示
     */
    private List<String> relatedDiseases;

    /**
     * 是否需要关注
     */
    private Boolean needAttention;

    /**
     * 优先级（HIGH-高, MEDIUM-中, LOW-低）
     */
    private String priority;
}
