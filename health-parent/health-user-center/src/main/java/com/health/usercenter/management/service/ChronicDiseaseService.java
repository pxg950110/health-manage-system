package com.health.usercenter.management.service;

import com.health.usercenter.management.entity.ChronicDiseaseRecord;
import com.health.usercenter.management.entity.DiseaseType;
import com.health.usercenter.management.entity.FollowUpRecord;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 慢病管理服务接口
 */
public interface ChronicDiseaseService {
    
    // 慢病档案管理
    ChronicDiseaseRecord create(ChronicDiseaseRecord record);
    ChronicDiseaseRecord getById(Long id);
    ChronicDiseaseRecord update(Long id, ChronicDiseaseRecord record);
    void delete(Long id);
    List<ChronicDiseaseRecord> getByPatientId(Long patientId);
    
    // 分页查询
    Page<ChronicDiseaseRecord> search(int page, int size, Long patientId, String patientName,
                                       String diseaseName, String diseaseCategory, String status,
                                       String severity, Boolean hasFollowUpDue);
    
    // 状态管理
    void updateStatus(Long id, String status);
    void updateFollowUpPlan(Long id, LocalDate nextFollowUp, Integer followUpFrequency);
    
    // 随访相关
    List<ChronicDiseaseRecord> getPendingFollowUps(int days);
    FollowUpRecord createFollowUp(Long chronicId, FollowUpRecord followUp);
    List<FollowUpRecord> getFollowUps(Long chronicId);
    List<FollowUpRecord> getPatientFollowUps(Long patientId);
    
    // 统计
    Map<String, Object> getStatistics();
    
    // 疾病类型
    List<DiseaseType> getDiseaseTypes(String category);
    List<String> getCategories();
}

