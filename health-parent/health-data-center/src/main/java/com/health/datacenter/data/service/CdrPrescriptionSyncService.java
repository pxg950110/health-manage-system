package com.health.datacenter.data.service;

import com.health.datacenter.data.dto.CdrPrescriptionResponseDTO;
import com.health.datacenter.data.dto.CdrPrescriptionSyncDTO;
import com.health.datacenter.data.dto.MedicationListDTO;
import com.health.datacenter.data.dto.MedicationReminderDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * CDR处方同步服务接口
 * 提供处方的同步、查询、用药提醒计算等功能
 */
public interface CdrPrescriptionSyncService {

    /**
     * 同步单条处方记录
     *
     * @param request 处方同步请求
     * @return 同步结果，包含处方详情、用药提醒和相互作用预警
     */
    PrescriptionSyncResult syncPrescription(CdrPrescriptionSyncDTO request);

    /**
     * 批量同步处方记录
     *
     * @param requests 处方同步请求列表
     * @return 批量同步结果
     */
    BatchPrescriptionSyncResult batchSyncPrescription(List<CdrPrescriptionSyncDTO> requests);

    /**
     * 查询患者处方历史
     *
     * @param patientId 患者ID
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @return 处方列表
     */
    List<CdrPrescriptionResponseDTO> getPatientPrescriptionHistory(String patientId,
                                                                   LocalDate startDate,
                                                                   LocalDate endDate);

    /**
     * 获取处方详情
     *
     * @param prescriptionId 处方ID
     * @return 处方详情（包含药品列表）
     */
    CdrPrescriptionResponseDTO getPrescriptionDetail(String prescriptionId);

    /**
     * 获取患者当前有效处方
     *
     * @param patientId 患者ID
     * @return 当前有效处方列表
     */
    List<CdrPrescriptionResponseDTO> getCurrentPrescriptions(String patientId);

    /**
     * 获取患者用药清单
     *
     * @param patientId 患者ID
     * @return 用药清单
     */
    MedicationListDTO getPatientMedicationList(String patientId);

    /**
     * 获取患者用药提醒列表
     *
     * @param patientId 患者ID
     * @return 用药提醒列表
     */
    List<MedicationReminderDTO> getPatientMedicationReminders(String patientId);

    /**
     * 删除处方记录
     *
     * @param prescriptionId 处方ID
     */
    void deletePrescription(String prescriptionId);

    /**
     * 检查处方是否重复
     *
     * @param prescriptionId 处方ID
     * @return 是否重复
     */
    boolean isDuplicatePrescription(String prescriptionId);

    /**
     * 计算用药提醒
     *
     * @param patientId    患者ID
     * @param prescriptionId 处方ID
     * @return 用药提醒列表
     */
    List<MedicationReminderDTO> calculateMedicationReminders(String patientId, String prescriptionId);

    /**
     * 检测药物相互作用
     *
     * @param patientId 患者ID
     * @param items     处方药品列表
     * @return 相互作用预警列表
     */
    List<CdrPrescriptionResponseDTO.DrugInteractionAlertDTO> checkDrugInteractions(
            String patientId, List<CdrPrescriptionSyncDTO.PrescriptionItemSyncDTO> items);

    /**
     * 处方同步结果
     */
    record PrescriptionSyncResult(
            CdrPrescriptionResponseDTO prescription,
            List<MedicationReminderDTO> reminders,
            List<CdrPrescriptionResponseDTO.DrugInteractionAlertDTO> interactionAlerts,
            Integer drugCount
    ) {
    }

    /**
     * 批量处方同步结果
     */
    record BatchPrescriptionSyncResult(
            int totalCount,
            int successCount,
            int failureCount,
            List<String> errorMessages
    ) {
    }
}
