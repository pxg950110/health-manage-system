package com.health.datacenter.data.service;

import com.health.datacenter.data.dto.CdrExamOrderSyncDTO;
import com.health.datacenter.data.dto.CdrExamReportResponseDTO;
import com.health.datacenter.data.dto.CdrExamReportSyncDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * CDR检查报告同步服务接口
 * 提供检查报告和检查申请的同步、查询、数据处理等功能
 */
public interface CdrExamSyncService {

    /**
     * 同步单条检查报告
     *
     * @param request 检查报告同步请求
     * @return 同步结果，包含报告详情
     */
    ExamReportSyncResult syncExamReport(CdrExamReportSyncDTO request);

    /**
     * 批量同步检查报告
     *
     * @param requests 检查报告同步请求列表
     * @return 批量同步结果
     */
    BatchExamReportSyncResult batchSyncExamReport(List<CdrExamReportSyncDTO> requests);

    /**
     * 同步检查申请单
     *
     * @param request 检查申请同步请求
     * @return 同步结果
     */
    ExamOrderSyncResult syncExamOrder(CdrExamOrderSyncDTO request);

    /**
     * 批量同步检查申请单
     *
     * @param requests 检查申请同步请求列表
     * @return 批量同步结果
     */
    BatchExamOrderSyncResult batchSyncExamOrder(List<CdrExamOrderSyncDTO> requests);

    /**
     * 查询患者检查历史
     *
     * @param patientId 患者ID
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @return 检查报告列表
     */
    List<CdrExamReportResponseDTO> getPatientExamHistory(String patientId, LocalDate startDate, LocalDate endDate);

    /**
     * 获取检查报告详情
     *
     * @param reportNo 报告号
     * @return 报告详情
     */
    CdrExamReportResponseDTO getExamReportDetail(String reportNo);

    /**
     * 获取患者最新检查报告
     *
     * @param patientId 患者ID
     * @param limit     返回数量
     * @return 最新报告列表
     */
    List<CdrExamReportResponseDTO> getLatestExamReports(String patientId, Integer limit);

    /**
     * 根据检查类型查询患者检查报告
     *
     * @param patientId 患者ID
     * @param examType  检查类型
     * @return 检查报告列表
     */
    List<CdrExamReportResponseDTO> getExamReportsByType(String patientId, String examType);

    /**
     * 根据检查部位查询患者检查报告
     *
     * @param patientId 患者ID
     * @param examPart  检查部位
     * @return 检查报告列表
     */
    List<CdrExamReportResponseDTO> getExamReportsByPart(String patientId, String examPart);

    /**
     * 删除检查报告
     *
     * @param reportNo 报告号
     */
    void deleteExamReport(String reportNo);

    /**
     * 检查报告是否重复
     *
     * @param patientId 患者ID
     * @param reportNo  报告号
     * @return 是否重复
     */
    boolean isDuplicateReport(String patientId, String reportNo);

    /**
     * 解析检查部位
     *
     * @param examPart 原始检查部位字符串
     * @return 解析后的部位列表
     */
    List<String> parseExamPart(String examPart);

    /**
     * 清洗报告内容
     *
     * @param rawContent 原始报告内容
     * @return 清洗后的内容
     */
    String cleanReportContent(String rawContent);

    /**
     * 检查报告同步结果
     */
    record ExamReportSyncResult(
            CdrExamReportResponseDTO report,
            boolean isAbnormal,
            List<String> abnormalKeywords
    ) {
    }

    /**
     * 批量检查报告同步结果
     */
    record BatchExamReportSyncResult(
            int totalCount,
            int successCount,
            int failureCount,
            List<ExamReportSyncResult> results,
            List<String> errorMessages
    ) {
    }

    /**
     * 检查申请同步结果
     */
    record ExamOrderSyncResult(
            String orderId,
            String orderNo,
            boolean isNew
    ) {
    }

    /**
     * 批量检查申请同步结果
     */
    record BatchExamOrderSyncResult(
            int totalCount,
            int successCount,
            int failureCount,
            List<String> errorMessages
    ) {
    }
}
