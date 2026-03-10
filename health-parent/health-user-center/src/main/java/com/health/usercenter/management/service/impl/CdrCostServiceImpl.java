package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.CostStatisticsDTO;
import com.health.usercenter.management.entity.CdrCostSummary;
import com.health.usercenter.management.entity.CdrInpatientCost;
import com.health.usercenter.management.entity.CdrOutpatientCost;
import com.health.usercenter.management.repository.CdrCostSummaryRepository;
import com.health.usercenter.management.repository.CdrInpatientCostRepository;
import com.health.usercenter.management.repository.CdrOutpatientCostRepository;
import com.health.usercenter.management.service.CdrCostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CdrCostServiceImpl implements CdrCostService {
    
    private final CdrOutpatientCostRepository outpatientCostRepository;
    private final CdrInpatientCostRepository inpatientCostRepository;
    private final CdrCostSummaryRepository costSummaryRepository;
    
    @Override
    public Page<CdrOutpatientCost> getOutpatientCostList(String empi, LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return outpatientCostRepository.findByConditions(empi, startDate, endDate, pageable);
    }
    
    @Override
    public Page<CdrInpatientCost> getInpatientCostList(String empi, LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return inpatientCostRepository.findByConditions(empi, startDate, endDate, pageable);
    }
    
    @Override
    public List<CdrCostSummary> getCostSummary(String empi, String startMonth, String endMonth) {
        if (startMonth != null && endMonth != null) {
            return costSummaryRepository.findByEmpiAndMonthRange(empi, startMonth, endMonth);
        }
        return costSummaryRepository.findByEmpiOrderBySummaryMonthDesc(empi);
    }
    
    @Override
    @Transactional(readOnly = true)
    public CostStatisticsDTO getCostStatistics(String empi) {
        Long outpatientCount = outpatientCostRepository.countByEmpi(empi);
        BigDecimal outpatientTotal = outpatientCostRepository.sumTotalFeeByEmpi(empi);
        BigDecimal outpatientInsurance = outpatientCostRepository.sumInsurancePayByEmpi(empi);
        
        Long inpatientCount = inpatientCostRepository.countByEmpi(empi);
        Integer inpatientDays = inpatientCostRepository.sumHospitalDaysByEmpi(empi);
        BigDecimal inpatientTotal = inpatientCostRepository.sumTotalFeeByEmpi(empi);
        BigDecimal inpatientInsurance = BigDecimal.ZERO; // TODO: 需要添加方法
        
        // 计算合计
        BigDecimal totalFee = (outpatientTotal != null ? outpatientTotal : BigDecimal.ZERO)
            .add(inpatientTotal != null ? inpatientTotal : BigDecimal.ZERO);
        BigDecimal totalInsurance = (outpatientInsurance != null ? outpatientInsurance : BigDecimal.ZERO);
        BigDecimal totalSelf = totalFee.subtract(totalInsurance);
        
        BigDecimal outpatientSelf = (outpatientTotal != null ? outpatientTotal : BigDecimal.ZERO)
            .subtract(outpatientInsurance != null ? outpatientInsurance : BigDecimal.ZERO);
        BigDecimal inpatientSelf = (inpatientTotal != null ? inpatientTotal : BigDecimal.ZERO);
        
        return new CostStatisticsDTO(
            outpatientCount != null ? outpatientCount : 0L,
            outpatientTotal != null ? outpatientTotal : BigDecimal.ZERO,
            outpatientInsurance != null ? outpatientInsurance : BigDecimal.ZERO,
            outpatientSelf,
            inpatientCount != null ? inpatientCount : 0L,
            inpatientDays != null ? inpatientDays : 0,
            inpatientTotal != null ? inpatientTotal : BigDecimal.ZERO,
            inpatientInsurance,
            inpatientSelf,
            totalFee,
            totalInsurance,
            totalSelf
        );
    }
}

