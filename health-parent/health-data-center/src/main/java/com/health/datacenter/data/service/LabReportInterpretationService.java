package com.health.datacenter.data.service;

import com.health.datacenter.data.dto.*;

import java.util.List;

/**
 * 检验报告智能解读服务接口
 * 提供检验报告的智能解读、异常分析、趋势分析和健康建议生成等功能
 */
public interface LabReportInterpretationService {

    /**
     * 根据报告号获取检验报告解读
     *
     * @param reportNo 报告号
     * @return 检验报告解读结果
     */
    LabInterpretationDTO interpretReport(String reportNo);

    /**
     * 根据报告号获取检验报告解读（带患者信息）
     *
     * @param reportNo 报告号
     * @param patientId 患者ID
     * @param includeTrend 是否包含趋势分析
     * @param includeAdvice 是否生成健康建议
     * @return 检验报告解读结果
     */
    LabInterpretationDTO interpretReport(String reportNo, String patientId,
                                         Boolean includeTrend, Boolean includeAdvice);

    /**
     * 获取患者检验解读汇总
     *
     * @param patientId 患者ID
     * @param months    查询月数
     * @return 患者检验解读汇总列表
     */
    List<LabInterpretationDTO> getPatientInterpretationSummary(String patientId, Integer months);

    /**
     * 获取指定检验项目的历史趋势分析
     *
     * @param patientId 患者ID
     * @param itemCode  项目编码
     * @param months    查询月数
     * @return 趋势分析结果
     */
    LabTrendAnalysisDTO analyzeTrend(String patientId, String itemCode, Integer months);

    /**
     * 获取检验项目参考范围
     *
     * @param itemCode 项目编码
     * @return 参考范围信息
     */
    LabReferenceRangeDTO getItemReferenceRange(String itemCode);

    /**
     * 根据患者信息获取检验项目参考范围
     *
     * @param itemCode 项目编码
     * @param age      患者年龄
     * @param gender   患者性别
     * @return 参考范围信息
     */
    LabReferenceRangeDTO getItemReferenceRange(String itemCode, Integer age, String gender);

    /**
     * 提交检验结果进行解读
     *
     * @param request 解读请求
     * @return 解读结果
     */
    LabInterpretationDTO interpretLabResults(LabReportInterpretRequest request);

    /**
     * 分析单个检验项目
     *
     * @param itemCode    项目编码
     * @param itemName    项目名称
     * @param resultValue 检验值
     * @param unit        单位
     * @param age         患者年龄
     * @param gender      患者性别
     * @return 项目分析结果
     */
    LabItemAnalysisDTO analyzeItem(String itemCode, String itemName, String resultValue,
                                   String unit, Integer age, String gender);

    /**
     * 生成健康建议
     *
     * @param itemAnalyses 项目分析列表
     * @param patientId    患者ID
     * @return 健康建议列表
     */
    List<HealthAdviceDTO> generateHealthAdvice(List<LabItemAnalysisDTO> itemAnalyses, String patientId);

    /**
     * 判断检验值是否异常
     *
     * @param itemCode    项目编码
     * @param resultValue 检验值
     * @param age         患者年龄
     * @param gender      患者性别
     * @return 异常标识（H-偏高, L-偏低, HH-严重偏高, LL-严重偏低, N-正常）
     */
    String evaluateAbnormal(String itemCode, String resultValue, Integer age, String gender);

    /**
     * 获取项目临床意义说明
     *
     * @param itemCode 项目编码
     * @return 临床意义说明
     */
    String getClinicalSignificance(String itemCode);

    /**
     * 批量解读检验报告
     *
     * @param reportNos 报告号列表
     * @return 解读结果列表
     */
    List<LabInterpretationDTO> batchInterpretReports(List<String> reportNos);
}
