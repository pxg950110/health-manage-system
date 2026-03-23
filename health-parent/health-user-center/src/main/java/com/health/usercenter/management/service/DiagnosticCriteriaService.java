package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.specialdisease.CreateDiagnosticCriteriaRequest;
import com.health.usercenter.management.dto.specialdisease.UpdateDiagnosticCriteriaRequest;
import com.health.usercenter.management.entity.DiagnosticCriteria;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 诊断标准服务接口
 */
public interface DiagnosticCriteriaService {

    /**
     * 创建诊断标准
     */
    DiagnosticCriteria create(CreateDiagnosticCriteriaRequest request);

    /**
     * 更新诊断标准
     */
    DiagnosticCriteria update(Long id, UpdateDiagnosticCriteriaRequest request);

    /**
     * 删除诊断标准
     */
    void delete(Long id);

    /**
     * 根据ID获取诊断标准
     */
    DiagnosticCriteria getById(Long id);

    /**
     * 根据编码获取诊断标准
     */
    DiagnosticCriteria getByCode(String criteriaCode);

    /**
     * 获取所有诊断标准
     */
    List<DiagnosticCriteria> getAll();

    /**
     * 根据专病类型ID获取诊断标准列表
     */
    List<DiagnosticCriteria> getByDiseaseTypeId(Long diseaseTypeId);

    /**
     * 根据专病类型ID和标准类型获取诊断标准
     */
    List<DiagnosticCriteria> getByDiseaseTypeIdAndCriteriaType(Long diseaseTypeId, String criteriaType);

    /**
     * 获取专病类型的必须诊断标准
     */
    List<DiagnosticCriteria> getRequiredCriteria(Long diseaseTypeId);

    /**
     * 分页查询诊断标准
     */
    Page<DiagnosticCriteria> search(int page, int size, Long diseaseTypeId, String criteriaType, String status);

    /**
     * 更新诊断标准状态
     */
    void updateStatus(Long id, String status);
}
