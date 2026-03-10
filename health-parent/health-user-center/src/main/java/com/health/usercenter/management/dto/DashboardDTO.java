package com.health.usercenter.management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘统计DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDTO {

    /**
     * 总体概览统计
     */
    private OverviewStats overviewStats;

    /**
     * 患者分布统计
     */
    private PatientDistribution patientDistribution;

    /**
     * 慢病统计
     */
    private List<ChronicDiseaseStat> chronicDiseaseStats;

    /**
     * 待办事项
     */
    private List<TodoItem> todoList;

    /**
     * 健康预警
     */
    private List<HealthAlert> healthAlerts;

    /**
     * 最近活动
     */
    private List<RecentActivity> recentActivities;

    /**
     * 总体概览统计
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OverviewStats {
        private Long totalPatients;
        private Long todayNew;
        private Long pendingFollowUp;
        private Long highRisk;
        private Integer totalGrowth; // 增长率
        private Integer todayGrowth;
        private Integer followUpGrowth;
        private Integer riskGrowth;
    }

    /**
     * 患者分布统计
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PatientDistribution {
        private Map<String, Long> statusDistribution;
        private Map<String, Long> riskDistribution;
        private Map<String, Long> genderDistribution;
        private Map<String, Long> ageDistribution;
    }

    /**
     * 慢病统计
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChronicDiseaseStat {
        private String diseaseName;
        private Long patientCount;
        private Long controlledCount;
        private Long uncontrolledCount;
        private Double controlRate;
        private String color;
    }

    /**
     * 待办事项
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TodoItem {
        private Long id;
        private String type;
        private String title;
        private String description;
        private Long count;
        private Boolean urgent;
        private String path;
    }

    /**
     * 健康预警
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HealthAlert {
        private Long id;
        private Long patientId;
        private String patientName;
        private String message;
        private String level; // high, medium, low
        private String time;
    }

    /**
     * 最近活动
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentActivity {
        private Long id;
        private String user;
        private String action;
        private String target;
        private String time;
        private String type; // primary, success, info, warning
    }
}

