package com.health.health.service;

import com.health.health.dto.CdrLabReportResponseDTO;
import com.health.health.dto.CdrLabReportSyncDTO;
import com.health.health.dto.LabAlertDTO;
import com.health.health.dto.LabTrendDataDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * CDR检验报告同步服务接口
 * 提供检验报告的同步、查询、趋势分析等功能
 */
public interface CdrLabSyncService {

    /**
     * 同步单条检验报告
     *
     * @param request 检验报告同步请求
     * @return 同步结果，包含报告详情和预警结果
     */
    LabReportSyncResult syncLabReport(CdrLabReportSyncDTO request);

    /**
     * 批量同步检验报告
     *
     * @param requests 检验报告同步请求列表
     * @return 批量同步结果
     */
    BatchLabReportSyncResult batchSyncLabReport(List<CdrLabReportSyncDTO> requests);

    /**
     * 查询患者检验历史
     *
     * @param patientId 患者ID
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @return 检验报告列表
     */
    List<CdrLabReportResponseDTO> getPatientLabHistory(String patientId, LocalDate startDate, LocalDate endDate);

    /**
     * 获取检验报告详情
     *
     * @param reportNo 报告号
     * @return 报告详情（包含结果项）
     */
    CdrLabReportResponseDTO getLabReportDetail(String reportNo);

    /**
     * 获取检验报告的结果项
     *
     * @param reportNo 报告号
     * @return 结果项列表
     */
    List<CdrLabReportResponseDTO.CdrLabResultResponseDTO> getLabReportResults(String reportNo);

    /**
     * 查询检验项目趋势
     *
     * @param patientId 患者ID
     * @param itemCode  项目编码
     * @param months    查询月数（默认12个月）
     * @return 趋势数据
     */
    LabTrendDataDTO getLabResultTrend(String patientId, String itemCode, Integer months);

    /**
     * 查询患者的异常检验结果
     *
     * @param patientId 患者ID
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @return 异常结果列表
     */
    List<CdrLabReportResponseDTO.CdrLabResultResponseDTO> getAbnormalResults(
            String patientId, LocalDate startDate, LocalDate endDate);

    /**
     * 删除检验报告
     *
     * @param reportNo 报告号
     */
    void deleteLabReport(String reportNo);

    /**
     * 检查检验报告是否重复
     *
     * @param patientId 患者ID
     * @param reportNo  报告号
     * @return 是否重复
     */
    boolean isDuplicateReport(String patientId, String reportNo);

    /**
     * 获取患者的最新检验报告
     *
     * @param patientId 患者ID
     * @param limit     返回数量
     * @return 最新报告列表
     */
    List<CdrLabReportResponseDTO> getLatestLabReports(String patientId, Integer limit);

    /**
     * 检验报告同步结果
     */
    record LabReportSyncResult(
            CdrLabReportResponseDTO report,
            List<LabAlertDTO> alerts,
            Integer abnormalCount,
            Integer criticalCount
    ) {
    }

    /**
     * 批量检验报告同步结果
     */
    record BatchLabReportSyncResult(
            int totalCount,
            int successCount,
            int failureCount,
            List<LabReportSyncResult> results,
            List<String> errorMessages
    ) {
    }
}
