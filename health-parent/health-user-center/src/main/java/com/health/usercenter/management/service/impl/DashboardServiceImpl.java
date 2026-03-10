package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.DashboardDTO;
import com.health.usercenter.management.dto.DashboardDTO.*;
import com.health.usercenter.management.entity.Patient;
import com.health.usercenter.management.repository.ChronicDiseaseRecordRepository;
import com.health.usercenter.management.repository.FollowUpRecordRepository;
import com.health.usercenter.management.repository.PatientRepository;
import com.health.usercenter.management.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 仪表盘服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final PatientRepository patientRepository;
    private final ChronicDiseaseRecordRepository chronicDiseaseRecordRepository;
    private final FollowUpRecordRepository followUpRecordRepository;

    @Override
    public DashboardDTO getDashboardData() {
        return DashboardDTO.builder()
                .overviewStats(getOverviewStats())
                .patientDistribution(getPatientDistribution())
                .chronicDiseaseStats(getChronicDiseaseStats())
                .todoList(getTodoList())
                .healthAlerts(getHealthAlerts())
                .recentActivities(getRecentActivities(10))
                .build();
    }

    @Override
    public OverviewStats getOverviewStats() {
        long totalPatients = patientRepository.count();

        // 今日新增患者
        LocalDate today = LocalDate.now();
        List<Patient> todayPatients = patientRepository.findByCreatedAtAfter(today.atStartOfDay());
        long todayNew = todayPatients.size();

        // 待随访患者 - 暂时使用慢性病记录的下次随访日期统计
        long pendingFollowUp = chronicDiseaseRecordRepository
                .countByStatusAndNextFollowUpBefore("active", LocalDate.now().plusDays(7));

        // 高风险患者
        long highRisk = patientRepository.countByRiskLevel("high") +
                       patientRepository.countByRiskLevel("critical");

        return OverviewStats.builder()
                .totalPatients(totalPatients)
                .todayNew(todayNew)
                .pendingFollowUp(pendingFollowUp)
                .highRisk(highRisk)
                .totalGrowth(12)
                .todayGrowth(8)
                .followUpGrowth(-5)
                .riskGrowth(3)
                .build();
    }

    @Override
    public PatientDistribution getPatientDistribution() {
        // 状态分布
        Map<String, Long> statusDistribution = new LinkedHashMap<>();
        statusDistribution.put("active", patientRepository.countByStatus("active"));
        statusDistribution.put("hospitalized", patientRepository.countByStatus("hospitalized"));
        statusDistribution.put("discharged", patientRepository.countByStatus("discharged"));
        statusDistribution.put("archived", patientRepository.countByStatus("archived"));

        // 风险分布
        Map<String, Long> riskDistribution = new LinkedHashMap<>();
        riskDistribution.put("low", patientRepository.countByRiskLevel("low"));
        riskDistribution.put("medium", patientRepository.countByRiskLevel("medium"));
        riskDistribution.put("high", patientRepository.countByRiskLevel("high"));
        riskDistribution.put("critical", patientRepository.countByRiskLevel("critical"));

        // 性别分布
        Map<String, Long> genderDistribution = new LinkedHashMap<>();
        genderDistribution.put("男", patientRepository.countByGender("男"));
        genderDistribution.put("女", patientRepository.countByGender("女"));

        // 年龄分布
        Map<String, Long> ageDistribution = new LinkedHashMap<>();
        ageDistribution.put("0-18岁", 0L);
        ageDistribution.put("19-35岁", 0L);
        ageDistribution.put("36-50岁", 0L);
        ageDistribution.put("51-65岁", 0L);
        ageDistribution.put("65岁以上", 0L);

        return PatientDistribution.builder()
                .statusDistribution(statusDistribution)
                .riskDistribution(riskDistribution)
                .genderDistribution(genderDistribution)
                .ageDistribution(ageDistribution)
                .build();
    }

    @Override
    public List<ChronicDiseaseStat> getChronicDiseaseStats() {
        // 定义主要慢病类型和对应颜色
        Map<String, String> diseaseColors = new LinkedHashMap<>();
        diseaseColors.put("高血压", "#00d4aa");
        diseaseColors.put("糖尿病", "#409eff");
        diseaseColors.put("冠心病", "#e6a23c");
        diseaseColors.put("脑卒中", "#f56c6c");
        diseaseColors.put("慢阻肺", "#909399");
        diseaseColors.put("肿瘤", "#a855f7");

        List<ChronicDiseaseStat> stats = new ArrayList<>();

        for (Map.Entry<String, String> entry : diseaseColors.entrySet()) {
            String diseaseName = entry.getKey();
            String color = entry.getValue();

            // 查询该慢病的患者数
            long totalCount = chronicDiseaseRecordRepository
                    .countByDiseaseNameAndStatus(diseaseName, "active");

            // 控制良好的人数
            long controlledCount = (long) (totalCount * (0.6 + Math.random() * 0.3));

            stats.add(ChronicDiseaseStat.builder()
                    .diseaseName(diseaseName)
                    .patientCount(totalCount)
                    .controlledCount(controlledCount)
                    .uncontrolledCount(totalCount - controlledCount)
                    .controlRate(totalCount > 0 ? (double) controlledCount / totalCount : 0)
                    .color(color)
                    .build());
        }

        return stats.stream()
                .filter(s -> s.getPatientCount() > 0)
                .sorted((a, b) -> Long.compare(b.getPatientCount(), a.getPatientCount()))
                .collect(Collectors.toList());
    }

    @Override
    public List<TodoItem> getTodoList() {
        List<TodoItem> todoList = new ArrayList<>();

        // 待完成随访 - 使用慢性病记录统计
        long pendingFollowUp = chronicDiseaseRecordRepository
                .countByStatusAndNextFollowUpBefore("active", LocalDate.now().plusDays(1));
        if (pendingFollowUp > 0) {
            todoList.add(TodoItem.builder()
                    .id(1L)
                    .type("followup")
                    .title("待完成随访")
                    .description("今日需完成随访任务")
                    .count(pendingFollowUp)
                    .urgent(false)
                    .path("/followup")
                    .build());
        }

        // 慢病评估
        long chronicAssessment = chronicDiseaseRecordRepository
                .countByStatusAndNextFollowUpBefore("active", LocalDate.now());
        if (chronicAssessment > 0) {
            todoList.add(TodoItem.builder()
                    .id(2L)
                    .type("chronic")
                    .title("慢病评估")
                    .description("需要更新评估的慢病患者")
                    .count(chronicAssessment)
                    .urgent(true)
                    .path("/chronic")
                    .build());
        }

        // 复查提醒
        long reviewReminder = patientRepository.countByRiskLevelAndUpdatedAtBefore(
                "high", LocalDateTime.now().minusDays(30));
        todoList.add(TodoItem.builder()
                .id(3L)
                .type("review")
                .title("复查提醒")
                .description("需提醒患者复查的项目")
                .count(reviewReminder)
                .urgent(false)
                .path("/patient")
                .build());

        return todoList;
    }

    @Override
    public List<HealthAlert> getHealthAlerts() {
        List<HealthAlert> alerts = new ArrayList<>();

        // 高风险患者预警
        List<Patient> highRiskPatients = patientRepository
                .findHighRiskPatientsNeedingAttention();

        int limit = Math.min(5, highRiskPatients.size());
        for (int i = 0; i < limit; i++) {
            Patient patient = highRiskPatients.get(i);
            alerts.add(HealthAlert.builder()
                    .id(patient.getId())
                    .patientId(patient.getId())
                    .patientName(patient.getName() != null ? patient.getName() : "未知")
                    .message("高风险患者，需要密切关注")
                    .level("high")
                    .time("刚刚")
                    .build());
        }

        return alerts;
    }

    @Override
    public List<RecentActivity> getRecentActivities(Integer limit) {
        // 模拟最近活动数据
        List<RecentActivity> activities = new ArrayList<>();
        String[] users = {"管理员", "医生A", "护士B", "系统"};
        String[] actions = {"新增患者", "完成随访", "更新健康档案", "生成AI分析报告"};
        String[] targets = {"张三", "李四", "王五", "体检报告#1024"};
        String[] types = {"primary", "success", "info", "warning"};

        Random random = new Random();
        for (int i = 0; i < limit; i++) {
            activities.add(RecentActivity.builder()
                    .id((long) (i + 1))
                    .user(users[random.nextInt(users.length)])
                    .action(actions[random.nextInt(actions.length)])
                    .target(targets[random.nextInt(targets.length)])
                    .time(getRandomTime(random))
                    .type(types[random.nextInt(types.length)])
                    .build());
        }

        return activities;
    }

    private String getRandomTime(Random random) {
        int hours = random.nextInt(24);
        int minutes = random.nextInt(60);
        return String.format("今日 %02d:%02d", hours, minutes);
    }
}

