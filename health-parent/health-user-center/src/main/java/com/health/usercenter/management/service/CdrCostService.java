package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.CostStatisticsDTO;
import com.health.usercenter.management.entity.CdrCostSummary;
import com.health.usercenter.management.entity.CdrInpatientCost;
import com.health.usercenter.management.entity.CdrOutpatientCost;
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
     *
     * @param empi 患者EMPI
     * @return 费用统计信息
     */
    CostStatisticsDTO getCostStatistics(String empi);
}

