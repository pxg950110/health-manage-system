package com.health.datacenter.data.service;

import com.health.datacenter.data.dto.CdrLabReportSyncDTO;
import com.health.datacenter.data.dto.LabAlertDTO;
import com.health.datacenter.data.dto.LabAlertRuleDTO;

import java.util.List;

/**
 * 检验预警服务接口
 * 提供检验危急值预警、异常趋势分析、预警规则管理等功能
 */
public interface LabAlertService {

    /**
     * 检查并创建检验预警
     *
     * @param report  检验报告
     * @param results 检验结果项列表
     * @param patient 患者信息
     * @return 创建的预警列表
     */
    List<LabAlertDTO> checkAndCreateAlerts(Object report, List<?> results, Object patient);

    /**
     * 检查单个结果是否触发预警
     *
     * @param patientId 患者ID
     * @param itemCode  项目编码
     * @param value     检验值
     * @param unit      单位
     * @return 预警信息（如果不触发则返回null）
     */
    LabAlertDTO checkValueAlert(String patientId, String itemCode, String value, String unit);

    /**
     * 检查趋势预警
     *
     * @param patientId 患者ID
     * @param itemCode  项目编码
     * @return 预警信息（如果不触发则返回null）
     */
    LabAlertDTO checkTrendAlert(String patientId, String itemCode);

    /**
     * 检查变化预警
     *
     * @param patientId   患者ID
     * @param itemCode    项目编码
     * @param currentValue 当前值
     * @return 预警信息（如果不触发则返回null）
     */
    LabAlertDTO checkDeltaAlert(String patientId, String itemCode, String currentValue);

    /**
     * 创建预警规则
     *
     * @param ruleDTO 预警规则DTO
     * @return 创建的规则
     */
    LabAlertRuleDTO createAlertRule(LabAlertRuleDTO ruleDTO);

    /**
     * 更新预警规则
     *
     * @param ruleId  规则ID
     * @param ruleDTO 预警规则DTO
     * @return 更新后的规则
     */
    LabAlertRuleDTO updateAlertRule(Long ruleId, LabAlertRuleDTO ruleDTO);

    /**
     * 删除预警规则
     *
     * @param ruleId 规则ID
     */
    void deleteAlertRule(Long ruleId);

    /**
     * 获取项目的所有预警规则
     *
     * @param itemCode 项目编码
     * @return 预警规则列表
     */
    List<LabAlertRuleDTO> getItemAlertRules(String itemCode);

    /**
     * 获取所有启用的预警规则
     *
     * @return 预警规则列表
     */
    List<LabAlertRuleDTO> getAllEnabledRules();

    /**
     * 获取患者的预警列表
     *
     * @param patientId 患者ID
     * @param unreadOnly 是否只查询未读
     * @return 预警列表
     */
    List<LabAlertDTO> getPatientAlerts(String patientId, Boolean unreadOnly);

    /**
     * 标记预警为已读
     *
     * @param alertId 预警ID
     */
    void markAlertAsRead(Long alertId);

    /**
     * 处理预警
     *
     * @param alertId 预警ID
     * @param note    处理备注
     */
    void resolveAlert(Long alertId, String note);

    /**
     * 批量同步检验报告时检查预警
     *
     * @param requests 检验报告同步请求列表
     * @return 预警列表
     */
    List<LabAlertDTO> batchCheckAlerts(List<CdrLabReportSyncDTO> requests);

    /**
     * 评估参考范围
     *
     * @param value          检验值
     * @param referenceRange 参考范围
     * @return 异常标识（H-偏高, L-偏低, N-正常）
     */
    String evaluateReferenceRange(String value, String referenceRange);

    /**
     * 判断是否为危急值
     *
     * @param itemCode 项目编码
     * @param value    检验值
     * @return 是否为危急值
     */
    boolean isCriticalValue(String itemCode, String value);
}
