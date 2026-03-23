package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.specialdisease.SpecialDiseaseStatisticsDTO;
import com.health.usercenter.management.entity.SpecialDiseaseType;
import com.health.usercenter.management.repository.SpecialDiseaseRecordRepository;
import com.health.usercenter.management.repository.SpecialDiseaseTypeRepository;
import com.health.usercenter.management.service.SpecialDiseaseStatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 专病统计服务实现
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SpecialDiseaseStatisticsServiceImpl implements SpecialDiseaseStatisticsService {

    private final SpecialDiseaseTypeRepository specialDiseaseTypeRepository;
    private final SpecialDiseaseRecordRepository specialDiseaseRecordRepository;

    @Override
    public SpecialDiseaseStatisticsDTO getOverview() {
        // 统计专病类型
        long totalTypes = specialDiseaseTypeRepository.count();
        long activeTypes = specialDiseaseTypeRepository.countByStatus("active");

        // 统计专病档案
        long totalRecords = specialDiseaseRecordRepository.count();
        long activeRecords = specialDiseaseRecordRepository.countByStatus("active");

        // 统计活跃患者
        long activePatients = specialDiseaseRecordRepository.countDistinctActivePatients();

        // 状态分布
        Map<String, Long> statusDistribution = new HashMap<>();
        List<SpecialDiseaseType> allTypes = specialDiseaseTypeRepository.findAll();
        Map<String, Long> statusCount = new HashMap<>();
        for (SpecialDiseaseType type : allTypes) {
            String status = type.getStatus() != null ? type.getStatus() : "unknown";
            statusCount.merge(status, 1L, Long::sum);
        }
        statusDistribution = statusCount;

        // 分类分布
        Map<String, Long> categoryDistribution = getCategoryDistribution();

        return SpecialDiseaseStatisticsDTO.builder()
                .totalTypes(totalTypes)
                .activeTypes(activeTypes)
                .totalRecords(totalRecords)
                .activeRecords(activeRecords)
                .activePatients(activePatients)
                .statusDistribution(statusDistribution)
                .categoryDistribution(categoryDistribution)
                .build();
    }

    @Override
    public List<SpecialDiseaseStatisticsDTO.DiseaseTypeStatistics> getByType() {
        List<SpecialDiseaseStatisticsDTO.DiseaseTypeStatistics> result = new ArrayList<>();

        // 获取所有激活的专病类型
        List<SpecialDiseaseType> types = specialDiseaseTypeRepository.findByStatusOrderBySortOrderAsc("active");

        for (SpecialDiseaseType type : types) {
            long recordCount = specialDiseaseRecordRepository.findByDiseaseTypeId(type.getId()).size();
            long activeCount = specialDiseaseRecordRepository.countByDiseaseTypeIdAndStatusActive(type.getId());

            // 统计高危数量
            long highRiskCount = specialDiseaseRecordRepository.findByDiseaseTypeId(type.getId()).stream()
                    .filter(r -> "高危".equals(r.getRiskLevel()) || "极高危".equals(r.getRiskLevel()))
                    .count();

            result.add(SpecialDiseaseStatisticsDTO.DiseaseTypeStatistics.builder()
                    .diseaseTypeId(type.getId())
                    .diseaseCode(type.getDiseaseCode())
                    .diseaseName(type.getDiseaseName())
                    .recordCount(recordCount)
                    .activeCount(activeCount)
                    .highRiskCount(highRiskCount)
                    .build());
        }

        return result;
    }

    @Override
    public Map<String, Long> getCategoryDistribution() {
        Map<String, Long> distribution = new HashMap<>();

        // 获取所有分类
        List<String> categories = specialDiseaseTypeRepository.findAllCategories("active");

        for (String category : categories) {
            List<SpecialDiseaseType> types = specialDiseaseTypeRepository
                    .findByCategoryAndStatusOrderBySortOrderAsc(category, "active");
            distribution.put(category, (long) types.size());
        }

        return distribution;
    }

    @Override
    public Map<String, Object> getTrend(int months) {
        Map<String, Object> trend = new HashMap<>();

        // 获取过去N个月的趋势数据
        LocalDate now = LocalDate.now();
        List<Map<String, Object>> monthlyData = new ArrayList<>();

        for (int i = months - 1; i >= 0; i--) {
            LocalDate monthStart = now.minusMonths(i).withDayOfMonth(1);
            LocalDate monthEnd = monthStart.plusMonths(1).minusDays(1);

            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", monthStart.format(DateTimeFormatter.ofPattern("yyyy-MM")));
            // TODO: 实现按月统计逻辑
            monthData.put("newRecords", 0);
            monthData.put("activeRecords", 0);

            monthlyData.add(monthData);
        }

        trend.put("monthlyData", monthlyData);
        return trend;
    }
}
