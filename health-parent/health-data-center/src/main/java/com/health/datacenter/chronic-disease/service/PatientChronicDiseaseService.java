package com.health.datacenter.chronicdisease.service;

import com.health.common.dto.PageResult;
import com.health.datacenter.chronicdisease.dto.*;
import com.health.datacenter.chronicdisease.entity.PatientChronicDiseaseRecord;

import java.util.List;
import java.util.Map;

/**
 * 患者专病记录服务接口
 */
public interface PatientChronicDiseaseService {

    // ========== 患者识别 ==========

    /**
     * 扫描识别新患者
     * @param diseaseConfigId 专病配置ID
     * @return 识别结果
     */
    ScanResultDTO scanNewPatients(String diseaseConfigId);

    /**
     * 刷新患者数据
     * @param empi 患者EMPI
     * @param diseaseCode 疾病代码
     * @return 更新后的记录
     */
    PatientChronicDiseaseRecord refreshPatientData(String empi, String diseaseCode);

    /**
     * 批量刷新患者数据
     * @param diseaseCode 疾病代码
     * @return 刷新结果
     */
    BatchRefreshResultDTO batchRefreshPatientData(String diseaseCode);

    // ========== 患者列表 ==========

    /**
     * 获取患者列表
     */
    PageResult<PatientChronicDiseaseDTO> listPatients(PatientQueryRequest request);

    /**
     * 获取患者详情
     */
    PatientChronicDiseaseDTO getPatientDetail(String empi, String diseaseCode);

    /**
     * 获取患者摘要
     */
    PatientSummaryDTO getPatientSummary(String empi, String diseaseCode);

    // ========== 指标数据 ==========

    /**
     * 获取患者当前指标
     */
    Map<String, IndicatorValueDTO> getCurrentIndicators(String empi, String diseaseCode);

    /**
     * 获取指标历史
     */
    List<IndicatorHistoryDTO> getIndicatorHistory(String empi, String diseaseCode, String indicatorCode, int limit);

    /**
     * 获取指标趋势
     */
    IndicatorTrendDTO getIndicatorTrend(String empi, String diseaseCode, String indicatorCode, String period);

    // ========== 历史数据 ==========

    /**
     * 获取患者CDR历史
     */
    PatientHistoryDTO getPatientHistory(String empi, String diseaseCode, List<String> types, int limit);

    // ========== 风险评估 ==========

    /**
     * 更新风险等级
     */
    void updateRiskLevel(String empi, String diseaseCode, String riskLevel, String reason);

    /**
     * 批量计算风险等级
     */
    RiskCalculationResultDTO calculateRiskLevels(String diseaseCode);

    // ========== 统计 ==========

    /**
     * 获取统计数据
     */
    DiseaseStatisticsDTO getStatistics(String diseaseCode, String period);

    /**
     * 获取待随访患者
     */
    PageResult<PendingFollowUpDTO> getPendingFollowUps(String diseaseCode, int page, int pageSize);

    // ========== 随访管理 ==========

    /**
     * 获取患者随访记录列表
     */
    PageResult<FollowUpRecordDTO> getFollowUps(String empi, String diseaseCode, int page, int pageSize);

    /**
     * 获取随访详情
     */
    FollowUpRecordDTO getFollowUpDetail(String empi, String diseaseCode, String followUpId);

    /**
     * 创建随访记录
     */
    FollowUpRecordDTO createFollowUp(String empi, FollowUpCreateRequest request, String operator);

    /**
     * 更新随访记录
     */
    FollowUpRecordDTO updateFollowUp(String empi, String followUpId, FollowUpUpdateRequest request, String operator);

    /**
     * 删除随访记录
     */
    void deleteFollowUp(String empi, String diseaseCode, String followUpId);

    // ========== DTO 定义 ==========

    record ScanResultDTO(
        int newCount,
        int totalCount,
        String scannedAt
    ) {}

    record BatchRefreshResultDTO(
        int refreshed,
        int failed,
        List<String> failedEmpis
    ) {}

    record RiskCalculationResultDTO(
        int updated,
        Map<String, Long> distribution
    ) {}
}
