package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.DashboardDTO;
import com.health.usercenter.management.dto.DashboardDTO.*;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘服务接口
 */
public interface DashboardService {

    /**
     * 获取仪表盘统计数据
     */
    DashboardDTO getDashboardData();

    /**
     * 获取总体概览统计
     */
    OverviewStats getOverviewStats();

    /**
     * 获取患者分布统计
     */
    PatientDistribution getPatientDistribution();

    /**
     * 获取慢病统计
     */
    List<ChronicDiseaseStat> getChronicDiseaseStats();

    /**
     * 获取待办事项
     */
    List<TodoItem> getTodoList();

    /**
     * 获取健康预警
     */
    List<HealthAlert> getHealthAlerts();

    /**
     * 获取最近活动
     */
    List<RecentActivity> getRecentActivities(Integer limit);
}

