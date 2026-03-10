package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 检验项目参考范围DTO
 * 提供检验项目的参考范围信息，支持不同年龄性别的差异化参考
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabReferenceRangeDTO {

    /**
     * 项目编码
     */
    private String itemCode;

    /**
     * 项目名称
     */
    private String itemName;

    /**
     * 项目英文名称
     */
    private String itemNameEn;

    /**
     * 项目分类
     */
    private String category;

    /**
     * 单位
     */
    private String unit;

    /**
     * 默认参考范围
     */
    private String defaultReferenceRange;

    /**
     * 默认参考下限
     */
    private BigDecimal defaultMin;

    /**
     * 默认参考上限
     */
    private BigDecimal defaultMax;

    /**
     * 参考范围列表（针对不同人群）
     */
    private List<ReferenceRangeDetail> referenceRanges;

    /**
     * 临床意义说明
     */
    private String clinicalSignificance;

    /**
     * 检测方法说明
     */
    private String testMethod;

    /**
     * 影响因素
     */
    private List<String> influencingFactors;

    /**
     * 参考范围详情
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReferenceRangeDetail {

        /**
         * 适用人群类型（ADULT_MALE-成年男性, ADULT_FEMALE-成年女性,
         * CHILD-儿童, ELDERLY-老年人, PREGNANT-孕妇等）
         */
        private String populationType;

        /**
         * 适用人群描述
         */
        private String populationDesc;

        /**
         * 年龄范围最小值
         */
        private Integer ageMin;

        /**
         * 年龄范围最大值
         */
        private Integer ageMax;

        /**
         * 性别（M-男, F-女, ALL-不限）
         */
        private String gender;

        /**
         * 参考范围描述
         */
        private String referenceRange;

        /**
         * 参考下限
         */
        private BigDecimal min;

        /**
         * 参考上限
         */
        private BigDecimal max;

        /**
         * 备注
         */
        private String note;
    }
}
