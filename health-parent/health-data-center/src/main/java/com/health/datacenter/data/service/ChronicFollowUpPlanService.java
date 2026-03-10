package com.health.datacenter.data.service;

import com.health.datacenter.data.entity.PatientDisease;
import com.health.datacenter.data.entity.FollowUpPlan;
import com.health.datacenter.data.entity.FollowUpTask;
import com.health.datacenter.data.repository.PatientDiseaseRepository;
import com.health.datacenter.data.repository.FollowUpPlanRepository;
import com.health.datacenter.data.repository.FollowUpTaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 慢病随访计划自动生成服务
 * 根据慢病类型自动生成随访计划
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChronicFollowUpPlanService {

    private final FollowUpPlanRepository followUpPlanRepository;
    private final FollowUpTaskRepository followUpTaskRepository;
    private final PatientDiseaseRepository patientDiseaseRepository;

    /**
     * 根据慢病档案自动生成随访计划
     *
     * @param diseaseId 慢病档案ID
     * @return 随访计划ID
     */
    @Transactional
    public Long autoGenerateFollowUpPlan(Long diseaseId) {
        PatientDisease disease = patientDiseaseRepository.findById(diseaseId)
                .orElseThrow(() -> new IllegalArgumentException("慢病档案不存在: " + diseaseId));

        // 检查是否已有随访计划
        List<FollowUpPlan> existingPlans = followUpPlanRepository.findByDiseaseId(diseaseId);
        if (!existingPlans.isEmpty()) {
            log.info("慢病档案已有随访计划: diseaseId={}", diseaseId);
            return existingPlans.get(0).getId();
        }

        // 根据慢病类型确定随访频率
        int initialDays = getInitialFollowUpDays(disease.getNotes());
        int regularDays = getRegularFollowUpDays(disease.getNotes());

        // 创建随访计划
        FollowUpPlan plan = new FollowUpPlan();
        plan.setDiseaseId(diseaseId);
        plan.setUserId(disease.getUserId());
        plan.setPlanType("CHRONIC_DISEASE");
        plan.setPlanName(generatePlanName(disease));
        plan.setStatus("active");
        plan.setStartDate(LocalDateTime.now());
        plan.setEndDate(LocalDateTime.now().plusYears(1));
        plan.setFrequency(regularDays);
        plan.setCreatedTime(LocalDateTime.now());

        FollowUpPlan savedPlan = followUpPlanRepository.save(plan);

        // 创建初始随访任务
        createInitialFollowUpTask(savedPlan.getId(), disease, initialDays);

        // 创建定期随访任务
        createRegularFollowUpTasks(savedPlan.getId(), disease, regularDays);

        log.info("自动生成随访计划成功: planId={}, diseaseId={}", savedPlan.getId(), diseaseId);
        return savedPlan.getId();
    }

    /**
     * 创建初始随访任务
     */
    private void createInitialFollowUpTask(Long planId, PatientDisease disease, int days) {
        FollowUpTask task = new FollowUpTask();
        task.setPlanId(planId);
        task.setUserId(disease.getUserId());
        task.setTaskType("INITIAL");
        task.setTaskName("初始随访评估");
        task.setTaskContent(getInitialTaskContent(disease));
        task.setScheduledDate(LocalDateTime.now().plusDays(days));
        task.setStatus("pending");
        task.setPriority("HIGH");
        task.setCreatedTime(LocalDateTime.now());

        followUpTaskRepository.save(task);
        log.info("创建初始随访任务: planId={}, scheduledDate={}", planId, task.getScheduledDate());
    }

    /**
     * 创建定期随访任务
     */
    private void createRegularFollowUpTasks(Long planId, PatientDisease disease, int days) {
        // 创建接下来6个月的定期随访任务
        for (int i = 1; i <= 6; i++) {
            FollowUpTask task = new FollowUpTask();
            task.setPlanId(planId);
            task.setUserId(disease.getUserId());
            task.setTaskType("REGULAR");
            task.setTaskName(String.format("第%d次随访", i));
            task.setTaskContent(getRegularTaskContent(disease));
            task.setScheduledDate(LocalDateTime.now().plusDays(days * i));
            task.setStatus("pending");
            task.setPriority("MEDIUM");
            task.setCreatedTime(LocalDateTime.now());

            followUpTaskRepository.save(task);
        }

        log.info("创建定期随访任务: planId={}, count=6", planId);
    }

    /**
     * 获取初始随访天数
     */
    private int getInitialFollowUpDays(String notes) {
        if (notes != null) {
            if (notes.contains("DIABETES") || notes.contains("糖尿病")) {
                return 3; // 糖尿病3天内随访
            } else if (notes.contains("HYPERTENSION") || notes.contains("高血压")) {
                return 7; // 高血压1周内随访
            }
        }
        return 7; // 默认1周内
    }

    /**
     * 获取定期随访天数
     */
    private int getRegularFollowUpDays(String notes) {
        if (notes != null) {
            if (notes.contains("DIABETES") || notes.contains("糖尿病")) {
                return 14; // 糖尿病每2周随访
            } else if (notes.contains("HYPERTENSION") || notes.contains("高血压")) {
                return 30; // 高血压每月随访
            }
        }
        return 30; // 默认每月随访
    }

    /**
     * 生成计划名称
     */
    private String generatePlanName(PatientDisease disease) {
        String diseaseName = disease.getDiseaseId() != null
                ? disease.getDiseaseId().toString()
                : "慢病管理";
        return String.format("%s随访计划", diseaseName);
    }

    /**
     * 获取初始任务内容
     */
    private String getInitialTaskContent(PatientDisease disease) {
        StringBuilder content = new StringBuilder();
        content.append("1. 确认诊断信息\n");
        content.append("2. 评估当前症状\n");
        content.append("3. 调整治疗方案\n");
        content.append("4. 健康教育指导\n");

        if (disease.getNotes() != null) {
            if (disease.getNotes().contains("DIABETES") || disease.getNotes().contains("糖尿病")) {
                content.append("5. 血糖监测指导\n");
                content.append("6. 饮食控制指导\n");
                content.append("7. 足部检查\n");
            } else if (disease.getNotes().contains("HYPERTENSION") || disease.getNotes().contains("高血压")) {
                content.append("5. 血压监测指导\n");
                content.append("6. 生活方式干预\n");
                content.append("7. 并发症筛查\n");
            }
        }

        return content.toString();
    }

    /**
     * 获取定期任务内容
     */
    private String getRegularTaskContent(PatientDisease disease) {
        StringBuilder content = new StringBuilder();
        content.append("1. 症状评估\n");
        content.append("2. 用药依从性检查\n");
        content.append("3. 体征监测\n");

        if (disease.getNotes() != null) {
            if (disease.getNotes().contains("DIABETES") || disease.getNotes().contains("糖尿病")) {
                content.append("4. 血糖、糖化血红蛋白检测\n");
                content.append("5. 饮食运动评估\n");
            } else if (disease.getNotes().contains("HYPERTENSION") || disease.getNotes().contains("高血压")) {
                content.append("4. 血压检测\n");
                content.append("5. 心脑血管风险评估\n");
            }
        }

        return content.toString();
    }

    /**
     * 激活随访计划
     */
    @Transactional
    public void activateFollowUpPlan(Long planId) {
        followUpPlanRepository.findById(planId).ifPresent(plan -> {
            plan.setStatus("active");
            plan.setUpdatedTime(LocalDateTime.now());
            followUpPlanRepository.save(plan);
            log.info("激活随访计划: planId={}", planId);
        });
    }

    /**
     * 暂停随访计划
     */
    @Transactional
    public void suspendFollowUpPlan(Long planId, String reason) {
        followUpPlanRepository.findById(planId).ifPresent(plan -> {
            plan.setStatus("suspended");
            plan.setSuspendReason(reason);
            plan.setUpdatedTime(LocalDateTime.now());
            followUpPlanRepository.save(plan);
            log.info("暂停随访计划: planId={}, reason={}", planId, reason);
        });
    }

    /**
     * 完成随访计划
     */
    @Transactional
    public void completeFollowUpPlan(Long planId) {
        followUpPlanRepository.findById(planId).ifPresent(plan -> {
            plan.setStatus("completed");
            plan.setCompletedTime(LocalDateTime.now());
            plan.setUpdatedTime(LocalDateTime.now());
            followUpPlanRepository.save(plan);
            log.info("完成随访计划: planId={}", planId);
        });
    }
}
