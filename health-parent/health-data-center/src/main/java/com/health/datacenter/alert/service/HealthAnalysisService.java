package com.health.datacenter.alert.service;

import com.health.datacenter.alert.vo.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 健康数据分析服务接口
 */
public interface HealthAnalysisService {

    /**
     * 获取患者健康数据概览
     * @param patientId 患者ID
     * @return 健康概览数据
     */
    HealthOverviewVO getPatientOverview(Long patientId);

    /**
     * 批量获取患者健康概览
     * @param patientIds 患者ID列表
     * @return 患者ID到健康概览的映射
     */
    Map<Long, HealthOverviewVO> batchGetPatientOverview(List<Long> patientIds);

    /**
     * 获取健康指标趋势
     * @param patientId 患者ID
     * @param metricType 指标类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 趋势数据列表
     */
    List<MetricTrendVO> getMetricTrend(Long patientId, String metricType, LocalDate startDate, LocalDate endDate);

    /**
     * 获取健康数据统计
     * @param patientId 患者ID
     * @param period 统计周期（week/month/quarter/year）
     * @return 统计数据
     */
    HealthStatisticsVO getHealthStatistics(Long patientId, String period);

    /**
     * 获取健康数据对比
     * @param patientId 患者ID
     * @param compareWith 对比周期（last_week/last_month/last_quarter）
     * @return 对比数据
     */
    HealthComparisonVO getHealthComparison(Long patientId, String compareWith);

    /**
     * 获取健康风险分析
     * @param patientId 患者ID
     * @return 风险分析结果
     */
    RiskAnalysisVO getRiskAnalysis(Long patientId);

    /**
     * 获取异常健康数据列表
     * @param patientId 患者ID
     * @param dataType 数据类型（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 分页异常数据
     */
    PageResult<AbnormalDataVO> getAbnormalData(Long patientId, String dataType, Integer page, Integer size);

    /**
     * 获取健康数据完成度
     * @param patientId 患者ID
     * @return 数据完成度信息
     */
    DataCompletionVO getDataCompletion(Long patientId);

    /**
     * 导出健康数据报告
     * @param patientId 患者ID
     * @param format 报告格式（pdf/excel）
     * @param reportType 报告类型（comprehensive/summary/trend）
     * @return 报告字节数组
     */
    byte[] exportHealthReport(Long patientId, String format, String reportType);
}
