package com.health.management.service;

import com.health.management.dto.CostStatisticsDTO;
import com.health.management.entity.CdrCostSummary;
import com.health.management.entity.CdrInpatientCost;
import com.health.management.entity.CdrOutpatientCost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface CdrCostService {
    
    /**
     * 门诊费用列表
     */
    Page<CdrOutpatientCost> getOutpatientCostList(String empi, LocalDate startDate, LocalDate endDate, Pageable pageable);
    
    /**
     * 住院费用列表
     */
    Page<CdrInpatientCost> getInpatientCostList(String empi, LocalDate startDate, LocalDate endDate, Pageable pageable);
    
    /**
     * 费用月度汇总
     */
    List<CdrCostSummary> getCostSummary(String empi, String startMonth, String endMonth);
    
    /**
     * 费用统计
     */
    CostStatisticsDTO getCostStatistics(String empi);
    
    /**
     * 费用统计DTO
     */
    record CostStatisticsDTO(
        Long outpatientCount,
        BigDecimal outpatientTotal,
        BigDecimal outpatientInsurance,
        BigDecimal outpatientSelf,
        Long inpatientCount,
        Integer inpatientDays,
        BigDecimal inpatientTotal,
        BigDecimal inpatientInsurance,
        BigDecimal inpatientSelf,
        BigDecimal totalFee,
        BigDecimal totalInsurance,
        BigDecimal totalSelf
    ) {}
}
