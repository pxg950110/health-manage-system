package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.AllergyDTO;

import java.util.List;

/**
 * 患者过敏史服务接口
 */
public interface PatientAllergyService {

    /**
     * 获取患者的所有过敏史
     */
    List<AllergyDTO> getByPatientId(Long patientId);

    /**
     * 获取患者指定类型的过敏史
     */
    List<AllergyDTO> getByPatientIdAndType(Long patientId, String allergenType);

    /**
     * 根据ID获取过敏史详情
     */
    AllergyDTO getById(Long id);

    /**
     * 创建过敏史记录
     */
    AllergyDTO create(Long patientId, AllergyDTO dto);

    /**
     * 更新过敏史记录
     */
    AllergyDTO update(Long id, AllergyDTO dto);

    /**
     * 删除过敏史记录
     */
    void delete(Long id);

    /**
     * 批量删除患者的过敏史
     */
    void deleteByPatientId(Long patientId);

    /**
     * 统计患者的过敏史数量
     */
    long countByPatientId(Long patientId);

    /**
     * 检查患者是否对某种过敏原过敏
     */
    boolean existsAllergy(Long patientId, String allergenName);
}
