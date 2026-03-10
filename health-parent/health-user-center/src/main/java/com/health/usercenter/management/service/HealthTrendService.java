package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.HealthTrendDTO;
import java.util.List;
import java.util.Map;

/**
 * 健康趋势服务接口
 */
public interface HealthTrendService {

    /**
     * 获取血压趋势数据
     */
    List<HealthTrendDTO> getBloodPressureTrend(String patientId, Integer days);

    /**
     * 获取血糖趋势数据
     */
    List<HealthTrendDTO> getBloodSugarTrend(String patientId, Integer days);

    /**
     * 获取心率趋势数据
     */
    List<HealthTrendDTO> getHeartRateTrend(String patientId, Integer days);

    /**
     * 获取体重趋势数据
     */
    List<HealthTrendDTO> getWeightTrend(String patientId, Integer days);

    /**
     * 获取健康数据统计
     */
    Map<String, Object> getHealthStatistics(String patientId, Integer days);
}

