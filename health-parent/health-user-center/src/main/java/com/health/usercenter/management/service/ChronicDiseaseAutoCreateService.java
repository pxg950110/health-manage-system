package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.AutoCreateRequestDTO;
import com.health.usercenter.management.dto.AutoCreateResultDTO;
import com.health.usercenter.management.dto.PendingDiagnosisDTO;
import com.health.usercenter.management.entity.AutoCreateLog;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

/**
 * 慢病自动建档服务接口
 * <p>
 * 提供慢病档案自动创建的业务逻辑，包括：
 * <ul>
 *   <li>监听诊断数据变更，判断是否为慢病诊断</li>
 *   <li>检查患者是否已存在慢病档案</li>
 *   <li>自动创建慢病档案</li>
 *   <li>生成初始随访计划</li>
 *   <li>记录建档日志</li>
 * </ul>
 * </p>
 *
 * @author Health Management System
 * @since 1.0.0
 */
public interface ChronicDiseaseAutoCreateService {

    /**
     * 根据诊断ID自动创建慢病档案
     * <p>
     * 该方法会：
     * <ol>
     *   <li>检查诊断是否为慢病诊断</li>
     *   <li>检查患者是否已存在相同类型的慢病档案</li>
     *   <li>如果不存在，则创建慢病档案</li>
     *   <li>生成初始随访计划</li>
     *   <li>记录建档日志</li>
     * </ol>
     * </p>
     *
     * @param diagnosisId 诊断ID
     * @param source      建档触发源
     * @return 建档结果
     */
    AutoCreateResultDTO autoCreateByDiagnosis(Long diagnosisId, AutoCreateLog.Source source);

    /**
     * 批量处理待建档诊断
     * <p>
     * 批量处理符合条件的诊断，创建慢病档案
     * </p>
     *
     * @param limit 最大处理数量
     * @return 建档结果列表
     */
    List<AutoCreateResultDTO> processPendingDiagnoses(int limit);

    /**
     * 手动触发建档
     * <p>
     * 根据请求参数手动创建慢病档案
     * </p>
     *
     * @param request    建档请求
     * @param operatorId 操作人ID
     * @return 建档结果
     */
    AutoCreateResultDTO manualCreate(AutoCreateRequestDTO request, Long operatorId);

    /**
     * 检查诊断是否为慢病诊断
     *
     * @param diagnosisCode 诊断编码（ICD编码）
     * @return 是否为慢病诊断
     */
    boolean isChronicDiagnosis(String diagnosisCode);

    /**
     * 根据ICD编码匹配慢病类型
     *
     * @param diagnosisCode 诊断编码（ICD编码）
     * @return 慢病类型分类
     */
    String matchChronicType(String diagnosisCode);

    /**
     * 检查患者是否已存在指定类型的慢病档案
     *
     * @param patientId      患者ID
     * @param diagnosisCode  诊断编码
     * @return 是否已存在
     */
    boolean hasExistingRecord(Long patientId, String diagnosisCode);

    /**
     * 查询待建档诊断列表
     * <p>
     * 查询符合条件的慢病诊断，但尚未创建档案的诊断记录
     * </p>
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param limit     最大数量
     * @return 待建档诊断列表
     */
    List<PendingDiagnosisDTO> getPendingDiagnoses(LocalDate startDate, LocalDate endDate, int limit);

    /**
     * 查询建档日志
     *
     * @param patientId 患者ID（可选）
     * @param status    建档状态（可选）
     * @param source    触发源（可选）
     * @param page      页码
     * @param size      每页大小
     * @return 建档日志分页结果
     */
    Page<AutoCreateLog> getLogs(Long patientId, String status, String source, int page, int size);

    /**
     * 根据ID查询建档日志
     *
     * @param logId 日志ID
     * @return 建档日志
     */
    AutoCreateLog getLogById(Long logId);

    /**
     * 创建建档日志
     *
     * @param patientId     患者ID
     * @param diagnosisId   诊断ID
     * @param diagnosisCode 诊断编码
     * @param diagnosisName 诊断名称
     * @param source        触发源
     * @param status        建档状态
     * @return 建档日志
     */
    AutoCreateLog createLog(Long patientId, Long diagnosisId, String diagnosisCode,
                             String diagnosisName, AutoCreateLog.Source source, AutoCreateLog.Status status);

    /**
     * 更新建档日志
     *
     * @param logId          日志ID
     * @param status         建档状态
     * @param chronicRecordId 慢病档案ID
     * @param errorMessage   错误消息
     * @param durationMs     处理耗时
     */
    void updateLog(Long logId, AutoCreateLog.Status status, Long chronicRecordId,
                    String errorMessage, Long durationMs);

    /**
     * 启用自动建档功能
     */
    void enableAutoCreate();

    /**
     * 禁用自动建档功能
     */
    void disableAutoCreate();

    /**
     * 检查自动建档功能是否启用
     *
     * @return 是否启用
     */
    boolean isAutoCreateEnabled();

    /**
     * 刷新ICD编码匹配配置
     */
    void refreshMatcherConfig();

    /**
     * 获取所有支持的慢病类型
     *
     * @return 慢病类型列表
     */
    List<IcdCodeMatcher.ChronicDiseaseTypeInfo> getSupportedTypes();

    /**
     * 删除指定日期之前的日志
     *
     * @param beforeDate 日期
     * @return 删除数量
     */
    int cleanOldLogs(LocalDate beforeDate);

    /**
     * 统计建档数据
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 统计结果
     */
    java.util.Map<String, Object> getStatistics(LocalDate startDate, LocalDate endDate);
}

