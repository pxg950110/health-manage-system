package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.HealthTrendDTO;
import com.health.usercenter.management.service.HealthTrendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 健康趋势服务实现
 */
@Slf4j
@Service
public class HealthTrendServiceImpl implements HealthTrendService {

    @Override
    public List<HealthTrendDTO> getBloodPressureTrend(String patientId, Integer days) {
        // TODO: 从数据库查询实际数据
        // 这里返回模拟数据
        return generateMockBloodPressureData(days);
    }

    @Override
    public List<HealthTrendDTO> getBloodSugarTrend(String patientId, Integer days) {
        return generateMockBloodSugarData(days);
    }

    @Override
    public List<HealthTrendDTO> getHeartRateTrend(String patientId, Integer days) {
        return generateMockHeartRateData(days);
    }

    @Override
    public List<HealthTrendDTO> getWeightTrend(String patientId, Integer days) {
        return generateMockWeightData(days);
    }

    @Override
    public Map<String, Object> getHealthStatistics(String patientId, Integer days) {
        Map<String, Object> stats = new HashMap<>();
        
        // 血压统计
        Map<String, Object> bpStats = new HashMap<>();
        bpStats.put("avgSystolic", 128);
        bpStats.put("avgDiastolic", 82);
        bpStats.put("maxSystolic", 145);
        bpStats.put("minSystolic", 115);
        bpStats.put("recordCount", 25);
        stats.put("bloodPressure", bpStats);
        
        // 血糖统计
        Map<String, Object> bsStats = new HashMap<>();
        bsStats.put("avgValue", 6.2);
        bsStats.put("maxValue", 8.5);
        bsStats.put("minValue", 4.8);
        bsStats.put("recordCount", 30);
        stats.put("bloodSugar", bsStats);
        
        // 心率统计
        Map<String, Object> hrStats = new HashMap<>();
        hrStats.put("avgValue", 75);
        hrStats.put("maxValue", 95);
        hrStats.put("minValue", 62);
        hrStats.put("recordCount", 25);
        stats.put("heartRate", hrStats);
        
        return stats;
    }

    // 生成模拟血压数据
    private List<HealthTrendDTO> generateMockBloodPressureData(Integer days) {
        List<HealthTrendDTO> list = new ArrayList<>();
        Random random = new Random();
        LocalDate today = LocalDate.now();
        
        for (int i = days - 1; i >= 0; i--) {
            HealthTrendDTO dto = new HealthTrendDTO();
            dto.setDate(today.minusDays(i).format(DateTimeFormatter.ISO_LOCAL_DATE));
            dto.setSystolic(120 + random.nextInt(30));
            dto.setDiastolic(70 + random.nextInt(20));
            list.add(dto);
        }
        
        return list;
    }

    // 生成模拟血糖数据
    private List<HealthTrendDTO> generateMockBloodSugarData(Integer days) {
        List<HealthTrendDTO> list = new ArrayList<>();
        Random random = new Random();
        LocalDate today = LocalDate.now();
        
        String[] types = {"空腹", "餐后2小时", "睡前"};
        
        for (int i = days - 1; i >= 0; i--) {
            HealthTrendDTO dto = new HealthTrendDTO();
            dto.setDate(today.minusDays(i).format(DateTimeFormatter.ISO_LOCAL_DATE));
            dto.setBloodSugar(4.0 + random.nextDouble() * 4);
            dto.setSugarType(types[random.nextInt(types.length)]);
            list.add(dto);
        }
        
        return list;
    }

    // 生成模拟心率数据
    private List<HealthTrendDTO> generateMockHeartRateData(Integer days) {
        List<HealthTrendDTO> list = new ArrayList<>();
        Random random = new Random();
        LocalDate today = LocalDate.now();
        
        for (int i = days - 1; i >= 0; i--) {
            HealthTrendDTO dto = new HealthTrendDTO();
            dto.setDate(today.minusDays(i).format(DateTimeFormatter.ISO_LOCAL_DATE));
            dto.setHeartRate(65 + random.nextInt(30));
            list.add(dto);
        }
        
        return list;
    }

    // 生成模拟体重数据
    private List<HealthTrendDTO> generateMockWeightData(Integer days) {
        List<HealthTrendDTO> list = new ArrayList<>();
        Random random = new Random();
        LocalDate today = LocalDate.now();
        double baseWeight = 70.0;
        
        for (int i = days - 1; i >= 0; i--) {
            HealthTrendDTO dto = new HealthTrendDTO();
            dto.setDate(today.minusDays(i).format(DateTimeFormatter.ISO_LOCAL_DATE));
            dto.setWeight(baseWeight + (random.nextDouble() - 0.5) * 2);
            list.add(dto);
        }
        
        return list;
    }
}

