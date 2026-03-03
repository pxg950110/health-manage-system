package com.health.health.service;

import com.health.health.entity.PatientDisease;
import com.health.health.repository.DoctorRepository;
import com.health.health.repository.PatientDiseaseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

/**
 * 医生自动分配服务
 * 根据科室/住址自动分配管理医生
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DoctorAssignmentService {

    private final DoctorRepository doctorRepository;
    private final PatientDiseaseRepository patientDiseaseRepository;

    /**
     * 为慢病患者自动分配医生
     *
     * @param diseaseId    慢病档案ID
     * @param diseaseType  慢病类型
     * @param patientArea 患者区域（可选）
     * @return 分配的医生ID
     */
    @Transactional
    public Long autoAssignDoctor(Long diseaseId, String diseaseType, String patientArea) {
        PatientDisease disease = patientDiseaseRepository.findById(diseaseId)
                .orElseThrow(() -> new IllegalArgumentException("慢病档案不存在: " + diseaseId));

        // 获取目标科室
        String department = getDepartmentByDiseaseType(diseaseType);

        // 查找可用医生
        List<Long> availableDoctors = findAvailableDoctors(department, patientArea);

        if (availableDoctors.isEmpty()) {
            log.warn("没有可用医生: department={}, area={}", department, patientArea);
            // 分配默认医生或管理员
            return assignDefaultDoctor(disease);
        }

        // 负载均衡分配
        Long assignedDoctorId = assignByLoadBalance(availableDoctors);

        // 更新慢病档案
        disease.setAssignedDoctorId(assignedDoctorId);
        disease.setAssignedTime(java.time.LocalDateTime.now());
        patientDiseaseRepository.save(disease);

        log.info("自动分配医生成功: diseaseId={}, doctorId={}", diseaseId, assignedDoctorId);
        return assignedDoctorId;
    }

    /**
     * 根据慢病类型获取目标科室
     */
    private String getDepartmentByDiseaseType(String diseaseType) {
        return switch (diseaseType) {
            case "HYPERTENSION", "CORONARY_HEART_DISEASE", "STROKE" -> "心内科";
            case "DIABETES" -> "内分泌科";
            case "COPD" -> "呼吸科";
            case "MALIGNANT_TUMOR" -> "肿瘤科";
            case "CHRONIC_KIDNEY_DISEASE" -> "肾内科";
            default -> "全科";
        };
    }

    /**
     * 查找可用医生
     */
    private List<Long> findAvailableDoctors(String department, String patientArea) {
        // 优先分配同区域的医生
        if (patientArea != null && !patientArea.isEmpty()) {
            List<Long> areaDoctors = doctorRepository.findActiveDoctorsByDepartmentAndArea(
                    department, patientArea);
            if (!areaDoctors.isEmpty()) {
                return areaDoctors;
            }
        }

        // 其次分配同科室的医生
        return doctorRepository.findActiveDoctorsByDepartment(department);
    }

    /**
     * 负载均衡分配
     */
    private Long assignByLoadBalance(List<Long> doctorIds) {
        // 获取每位医生的当前患者数
        Long minPatientCount = null;
        Long assignedDoctorId = null;

        for (Long doctorId : doctorIds) {
            Long patientCount = patientDiseaseRepository.countByAssignedDoctorId(doctorId);
            if (minPatientCount == null || patientCount < minPatientCount) {
                minPatientCount = patientCount;
                assignedDoctorId = doctorId;
            }
        }

        return assignedDoctorId != null ? assignedDoctorId : doctorIds.get(0);
    }

    /**
     * 分配默认医生
     */
    private Long assignDefaultDoctor(PatientDisease disease) {
        // 查找系统管理员医生
        List<Long> adminDoctors = doctorRepository.findAdminDoctors();
        if (!adminDoctors.isEmpty()) {
            Long adminDoctorId = adminDoctors.get(0);
            disease.setAssignedDoctorId(adminDoctorId);
            disease.setAssignedTime(java.time.LocalDateTime.now());
            patientDiseaseRepository.save(disease);
            return adminDoctorId;
        }

        return null;
    }

    /**
     * 重新分配医生
     */
    @Transactional
    public Long reassignDoctor(Long diseaseId, String reason) {
        PatientDisease disease = patientDiseaseRepository.findById(diseaseId)
                .orElseThrow(() -> new IllegalArgumentException("慢病档案不存在: " + diseaseId));

        String diseaseType = extractDiseaseType(disease);
        String patientArea = extractPatientArea(disease);

        return autoAssignDoctor(diseaseId, diseaseType, patientArea);
    }

    /**
     * 从档案中提取慢病类型
     */
    private String extractDiseaseType(PatientDisease disease) {
        if (disease.getNotes() != null) {
            if (disease.getNotes().contains("HYPERTENSION")) return "HYPERTENSION";
            if (disease.getNotes().contains("DIABETES")) return "DIABETES";
            if (disease.getNotes().contains("CORONARY")) return "CORONARY_HEART_DISEASE";
            if (disease.getNotes().contains("STROKE")) return "STROKE";
            if (disease.getNotes().contains("COPD")) return "COPD";
            if (disease.getNotes().contains("MALIGNANT")) return "MALIGNANT_TUMOR";
            if (disease.getNotes().contains("KIDNEY")) return "CHRONIC_KIDNEY_DISEASE";
        }
        return "UNKNOWN";
    }

    /**
     * 从档案中提取患者区域
     */
    private String extractPatientArea(PatientDisease disease) {
        // TODO: 从患者信息中获取区域
        // 这里需要关联查询患者表
        return null;
    }

    /**
     * 批量分配医生
     */
    @Transactional
    public int batchAssignDoctors(String diseaseType) {
        List<PatientDisease> unassignedDiseases = patientDiseaseRepository
                .findByAssignedDoctorIdIsNullAndIsActiveTrue();

        int count = 0;
        for (PatientDisease disease : unassignedDiseases) {
            try {
                autoAssignDoctor(disease.getId(), diseaseType, null);
                count++;
            } catch (Exception e) {
                log.error("分配医生失败: diseaseId={}", disease.getId(), e);
            }
        }

        log.info("批量分配医生完成: diseaseType={}, count={}", diseaseType, count);
        return count;
    }
}
