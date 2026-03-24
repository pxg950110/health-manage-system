package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.MedicalHistoryDTO;

import java.util.List;

/**
 * 患者病史服务接口
 */
public interface PatientMedicalHistoryService {

    /**
     * 获取患者的所有病史
     */
    List<MedicalHistoryDTO> getByPatientId(Long patientId);

    /**
     * 获取患者指定类型的病史
     */
    List<MedicalHistoryDTO> getByPatientIdAndType(Long patientId, String historyType);

    /**
    /**
     * 根据ID获取病史详情
     */
    MedicalHistoryDTO getById(Long id);

    /**
     * 创建病史记录
     */
    MedicalHistoryDTO create(Long patientId, MedicalHistoryDTO dto);

    /**
     * 更新病史记录
     */
    MedicalHistoryDTO update(Long id, MedicalHistoryDTO dto);

    /**
     * 删除病史记录
     */
    void delete(Long id);

    /**
     * 批量删除患者的病史
     */
    void deleteByPatientId(Long patientId);

    /**
     * 统计患者的病史数量
     */
    long countByPatientId(Long patientId);
}
