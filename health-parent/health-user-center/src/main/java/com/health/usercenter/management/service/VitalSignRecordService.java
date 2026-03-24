package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.VitalSignRecordDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 生命体征记录服务接口
 */
public interface VitalSignRecordService {

    /**
     * 创建生命体征记录
     */
    VitalSignRecordDTO create(Long patientId, VitalSignRecordDTO dto);

    /**
     * 更新生命体征记录
     */
    VitalSignRecordDTO update(Long id, VitalSignRecordDTO dto);

    /**
     * 根据ID获取记录
     */
    VitalSignRecordDTO getById(Long id);

    /**
     * 获取患者最新的生命体征记录
     */
    VitalSignRecordDTO getLatestByPatientId(Long patientId);

    /**
     * 分页查询患者生命体征记录
     */
    Page<VitalSignRecordDTO> getByPatientId(Long patientId, Pageable pageable);

    /**
     * 获取患者指定时间范围内的记录
     */
    List<VitalSignRecordDTO> getByPatientIdAndDateRange(Long patientId, LocalDateTime start, LocalDateTime end);

    /**
     * 获取最近N条记录
     */
    List<VitalSignRecordDTO> getRecentByPatientId(Long patientId, int limit);

    /**
     * 删除记录
     */
    void delete(Long id);

    /**
     * 获取血压趋势数据
     */
    List<Map<String, Object>> getBloodPressureTrend(Long patientId, int days);

    /**
     * 获取血糖趋势数据
     */
    List<Map<String, Object>> getBloodGlucoseTrend(Long patientId, int days);

    /**
     * 获取心率趋势数据
     */
    List<Map<String, Object>> getHeartRateTrend(Long patientId, int days);

    /**
     * 获取体重趋势数据
     */
    List<Map<String, Object>> getWeightTrend(Long patientId, int days);

    /**
     * 获取生命体征统计数据
     */
    Map<String, Object> getStatistics(Long patientId, int days);

    /**
     * 批量导入生命体征数据
     */
    List<VitalSignRecordDTO> batchImport(Long patientId, List<VitalSignRecordDTO> records);

    /**
     * 验证记录
     */
    VitalSignRecordDTO verify(Long id, Long verifiedBy);
}
