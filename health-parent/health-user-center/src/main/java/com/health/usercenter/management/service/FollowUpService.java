package com.health.usercenter.management.service;

import com.health.usercenter.management.entity.ChronicDiseaseRecord;
import com.health.usercenter.management.entity.FollowUpRecord;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 随访管理服务接口
 */
public interface FollowUpService {
    
    // 随访记录管理
    FollowUpRecord create(FollowUpRecord record);
    FollowUpRecord getById(Long id);
    FollowUpRecord update(Long id, FollowUpRecord record);
    void delete(Long id);
    
    // 分页查询
    Page<FollowUpRecord> search(int page, int size, Long patientId, Long chronicRecordId,
                                  String followUpType, String conditionAssessment,
                                  LocalDate startDate, LocalDate endDate);
    
    // 按患者/慢病查询
    List<FollowUpRecord> getByPatientId(Long patientId);
    List<FollowUpRecord> getByChronicRecordId(Long chronicRecordId);
    
    // 待随访管理
    List<ChronicDiseaseRecord> getPendingFollowUps(int days);
    List<ChronicDiseaseRecord> getOverdueFollowUps();
    
    // 随访完成
    FollowUpRecord complete(Long id, FollowUpRecord data);
    
    // 统计
    Map<String, Object> getStatistics();
}

