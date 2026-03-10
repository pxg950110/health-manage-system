package com.health.datacenter.data.service;

import com.health.datacenter.data.config.ChronicDiseaseRuleConfig;
import com.health.datacenter.data.dto.*;

import java.util.List;

/**
 * CDR诊断同步服务接口
 * 提供诊断数据的同步、验证、查询和慢病建档等功能
 */
public interface CdrDiagnosisSyncService {

    /**
     * 同步单条诊断记录
     *
     * @param request 诊断同步请求
     * @return 同步结果，包含诊断详情和慢病建档结果
     */
    DiagnosisSyncResult syncDiagnosis(CdrDiagnosisSyncDTO request);

    /**
     * 批量同步诊断记录
     *
     * @param requests 诊断同步请求列表
     * @return 批量同步结果
     */
    BatchDiagnosisSyncResult batchSyncDiagnosis(List<CdrDiagnosisSyncDTO> requests);

    /**
     * 查询患者诊断历史
     *
     * @param patientId 患者ID
     * @return 诊断历史列表
     */
    List<CdrDiagnosisResponseDTO> getPatientDiagnosisHistory(String patientId);

    /**
     * 获取诊断详情
     *
     * @param diagnosisId 诊断ID
     * @return 诊断详情
     */
    CdrDiagnosisResponseDTO getDiagnosisDetail(String diagnosisId);

    /**
     * 查询患者慢病诊断
     *
     * @param patientId 患者ID
     * @return 慢病诊断列表
     */
    List<CdrDiagnosisResponseDTO> getPatientChronicDiseaseDiagnosis(String patientId);

    /**
     * 删除诊断记录
     *
     * @param diagnosisId 诊断ID
     */
    void deleteDiagnosis(String diagnosisId);

    /**
     * 验证ICD-10编码
     *
     * @param icdCode   ICD编码
     * @param diagnosisName 诊断名称（辅助验证）
     * @return 验证结果
     */
    IcdCodeValidateResultDTO validateIcdCode(String icdCode, String diagnosisName);

    /**
     * 判断诊断是否为慢病
     *
     * @param icdCode ICD编码
     * @return 匹配的慢病类型列表
     */
    List<ChronicDiseaseRuleConfig.ChronicDiseaseMatchResult> identifyChronicDisease(String icdCode);

    /**
     * 检查诊断是否重复
     *
     * @param patientId     患者ID
     * @param diagnosisCode 诊断编码
     * @param diagnosisDate 诊断日期
     * @return 是否重复
     */
    boolean isDuplicateDiagnosis(String patientId, String diagnosisCode, java.time.LocalDate diagnosisDate);

    /**
     * 诊断同步结果
     */
    record DiagnosisSyncResult(
            CdrDiagnosisResponseDTO diagnosis,
            ChronicDiseaseAutoCreateDTO chronicDiseaseResult
    ) {
    }

    /**
     * 批量诊断同步结果
     */
    record BatchDiagnosisSyncResult(
            int totalCount,
            int successCount,
            int failureCount,
            List<DiagnosisSyncResult> results,
            List<String> errorMessages
    ) {
    }
}
