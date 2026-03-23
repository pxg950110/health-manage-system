package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.specialdisease.SpecialDiseaseStatisticsDTO;

import java.util.List;
import java.util.Map;

/**
 * 专病统计服务接口
 */
public interface SpecialDiseaseStatisticsService {

    /**
     * 获取统计概览
     */
    SpecialDiseaseStatisticsDTO getOverview();

    /**
     * 按专病类型统计
     */
    List<SpecialDiseaseStatisticsDTO.DiseaseTypeStatistics> getByType();

    /**
     * 获取分类分布
     */
    Map<String, Long> getCategoryDistribution();

    /**
     * 获取趋势数据
     * @param months 月数
     */
    Map<String, Object> getTrend(int months);
}
