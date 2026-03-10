package com.health.datacenter.data.service;

import com.health.datacenter.data.dto.*;

import java.time.LocalDate;
import java.util.List;

/**
 * CDR检验报告同步服务接口
 */
public interface CdrLabSyncService {

    /**
     * 同步检验报告
     */
    void syncLabReport(String reportId);

    /**
     * 同步检验报告并检查预警
     */
    void syncLabReportAndCheckAlert(Object cdcData);

    /**
     * 按日期范围同步检验报告
     */
    int syncLabReports(LocalDate startDate, LocalDate endDate);

    /**
     * 同步单条检验报告
     */
    LabReportSyncResult syncLabReport(CdrLabReportSyncDTO request);

    /**
     * 批量同步检验报告
     */
    BatchLabReportSyncResult batchSyncLabReport(List<CdrLabReportSyncDTO> requests);

    /**
     * 查询患者检验历史
     */
    List<CdrLabReportResponseDTO> getPatientLabHistory(String patientId, LocalDate startDate, LocalDate endDate);

    /**
     * 获取检验报告详情
     */
    CdrLabReportResponseDTO getLabReportDetail(String reportNo);

    /**
     * 获取检验报告的结果项
     */
    List<CdrLabReportResponseDTO.CdrLabResultResponseDTO> getLabReportResults(String reportNo);

    /**
     * 查询检验项目趋势
     */
    LabTrendDataDTO getLabResultTrend(String patientId, String itemCode, Integer months);

    /**
     * 查询异常检验结果
     */
    List<CdrLabReportResponseDTO.CdrLabResultResponseDTO> getAbnormalResults(String patientId, LocalDate startDate, LocalDate endDate);

    /**
     * 获取患者最新检验报告
     */
    List<CdrLabReportResponseDTO> getLatestLabReports(String patientId, Integer limit);

    /**
     * 删除检验报告
     */
    void deleteLabReport(String reportNo);

    /**
     * 单条检验报告同步结果
     */
    record LabReportSyncResult(
            CdrLabReportResponseDTO report,
            List<LabAlertDTO> alerts,
            Integer abnormalCount,
            Integer criticalCount
    ) {}

    /**
     * 批量检验报告同步结果
     */
    record BatchLabReportSyncResult(
            int totalCount,
            int successCount,
            int failureCount,
            List<String> errorMessages
    ) {}
}
