package com.health.usercenter.management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 费用统计DTO
 * <p>
 * 用于统计患者的门诊和住院费用信息
 * </p>
 *
 * @author Health Management System
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CostStatisticsDTO {

    /**
     * 门诊次数
     */
    private Long outpatientCount;

    /**
     * 门诊总费用
     */
    private BigDecimal outpatientTotal;

    /**
     * 门诊医保支付
     */
    private BigDecimal outpatientInsurance;

    /**
     * 门诊个人支付
     */
    private BigDecimal outpatientSelf;

    /**
     * 住院次数
     */
    private Long inpatientCount;

    /**
     * 住院天数
     */
    private Integer inpatientDays;

    /**
     * 住院总费用
     */
    private BigDecimal inpatientTotal;

    /**
     * 住院医保支付
     */
    private BigDecimal inpatientInsurance;

    /**
     * 住院个人支付
     */
    private BigDecimal inpatientSelf;

    /**
     * 总费用
     */
    private BigDecimal totalFee;

    /**
     * 总医保支付
     */
    private BigDecimal totalInsurance;

    /**
     * 总个人支付
     */
    private BigDecimal totalSelf;
}

