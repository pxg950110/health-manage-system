package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 处方药品项DTO
 * 用于展示处方中的单个药品信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionItemDTO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 处方明细ID
     */
    private String itemId;

    /**
     * 处方ID
     */
    private String prescriptionId;

    /**
     * 药品编码
     */
    private String drugCode;

    /**
     * 药品名称
     */
    private String drugName;

    /**
     * 药品通用名
     */
    private String genericName;

    /**
     * 规格
     */
    private String specification;

    /**
     * 剂型
     */
    private String dosageForm;

    /**
     * 剂型描述
     */
    private String dosageFormDesc;

    /**
     * 单次剂量
     */
    private String singleDose;

    /**
     * 剂量单位
     */
    private String doseUnit;

    /**
     * 用法
     */
    private String usage;

    /**
     * 用法描述
     */
    private String usageDesc;

    /**
     * 用法说明
     */
    private String usageInstruction;

    /**
     * 用药频次
     */
    private String frequency;

    /**
     * 频次描述
     */
    private String frequencyDesc;

    /**
     * 每日次数
     */
    private Integer dailyTimes;

    /**
     * 用药天数
     */
    private Integer durationDays;

    /**
     * 总数量
     */
    private Integer quantity;

    /**
     * 数量单位
     */
    private String quantityUnit;

    /**
     * 药品类别
     */
    private String drugCategory;

    /**
     * 是否贵重药品
     */
    private Boolean isExpensive;

    /**
     * 是否麻醉药品
     */
    private Boolean isNarcotic;

    /**
     * 是否精神药品
     */
    private Boolean isPsychotropic;

    /**
     * 是否抗生素
     */
    private Boolean isAntibiotic;

    /**
     * ATC编码
     */
    private String atcCode;

    /**
     * 是否已删除
     */
    private Boolean deleted;
}
