package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.CreateSpecialDiseaseRequest;
import com.health.usercenter.management.dto.UpdateSpecialDiseaseRequest;
import com.health.usercenter.management.entity.SpecialDiseaseRecord;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 专病档案服务接口
 */
public interface SpecialDiseaseService {

    /**
     * 创建专病档案
     */
    SpecialDiseaseRecord create(CreateSpecialDiseaseRequest request);

    /**
     * 根据ID获取专病档案
     */
    SpecialDiseaseRecord getById(Long id);

    /**
     * 更新专病档案
     */
    SpecialDiseaseRecord update(Long id, UpdateSpecialDiseaseRequest request);

    /**
     * 删除专病档案
     */
    void delete(Long id);

    /**
     * 获取患者的专病档案列表
     */
    List<SpecialDiseaseRecord> getByPatientId(Long patientId);

    /**
     * 分页查询
     */
    Page<SpecialDiseaseRecord> search(int page, int size, Long patientId, String patientName,
                                       Long diseaseTypeId, String diseaseName, String status,
                                       String severity, String riskLevel, Boolean hasFollowUpDue,
                                       String diseaseCode);

    /**
     * 更新状态
     */
    void updateStatus(Long id, String status);

    /**
     * 更新随访计划
     */
    void updateFollowUpPlan(Long id, LocalDate nextFollowUp, Integer followUpFrequency);

    /**
     * 获取待随访列表
     */
    List<SpecialDiseaseRecord> getPendingFollowUps(int days);

    /**
     * 获取统计数据
     */
    Map<String, Object> getStatistics();

    /**
     * 获取专病类型统计
     */
    List<Map<String, Object>> getDiseaseTypeStatistics();
}
