package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.AssessmentDTO;
import com.health.usercenter.management.dto.CreateAssessmentRequest;
import com.health.usercenter.management.entity.SpecialDiseaseAssessment;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

/**
 * 专病评估服务接口
 */
public interface SpecialDiseaseAssessmentService {

    /**
     * 创建评估记录
     */
    SpecialDiseaseAssessment create(Long recordId, CreateAssessmentRequest request);

    /**
     * 根据ID获取评估记录
     */
    SpecialDiseaseAssessment getById(Long id);

    /**
     * 获取专病档案的评估记录列表
     */
    List<SpecialDiseaseAssessment> getByRecordId(Long recordId);

    /**
     * 分页获取专病档案的评估记录
     */
    Page<SpecialDiseaseAssessment> getByRecordId(Long recordId, int page, int size);

    /**
     * 获取患者的评估记录列表
     */
    List<SpecialDiseaseAssessment> getByPatientId(Long patientId);

    /**
     * 获取最新评估记录
     */
    SpecialDiseaseAssessment getLatestByRecordId(Long recordId);

    /**
     * 获取指定日期范围内的评估记录
     */
    List<SpecialDiseaseAssessment> getByDateRange(LocalDate start, LocalDate end);

    /**
     * 获取评估模板
     */
    String getAssessmentTemplate(Long diseaseTypeId);

    /**
     * 删除评估记录
     */
    void delete(Long id);
}
