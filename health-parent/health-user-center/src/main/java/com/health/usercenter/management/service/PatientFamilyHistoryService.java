package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.FamilyHistoryDTO;

import java.util.List;

/**
 * 患者家族史服务接口
 */
public interface PatientFamilyHistoryService {

    /**
     * 获取患者的所有家族史
     */
    List<FamilyHistoryDTO> getByPatientId(Long patientId);

    /**
     * 获取患者一级亲属的家族史
     */
    List<FamilyHistoryDTO> getFirstDegreeRelatives(Long patientId);

    /**
     * 获取患者指定亲属关系的家族史
     */
    List<FamilyHistoryDTO> getByPatientIdAndRelationship(Long patientId, String relationship);

    /**
     * 根据ID获取家族史详情
     */
    FamilyHistoryDTO getById(Long id);

    /**
     * 创建家族史记录
     */
    FamilyHistoryDTO create(Long patientId, FamilyHistoryDTO dto);

    /**
     * 更新家族史记录
     */
    FamilyHistoryDTO update(Long id, FamilyHistoryDTO dto);

    /**
     * 删除家族史记录
     */
    void delete(Long id);

    /**
     * 批量删除患者的家族史
     */
    void deleteByPatientId(Long patientId);

    /**
     * 统计患者的家族史数量
     */
    long countByPatientId(Long patientId);

    /**
     * 搜索疾病相关家族史
     */
    List<FamilyHistoryDTO> searchByDiseaseName(Long patientId, String diseaseName);
}
