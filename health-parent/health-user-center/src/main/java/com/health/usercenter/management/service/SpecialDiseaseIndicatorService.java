package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.CreateIndicatorRequest;
import com.health.usercenter.management.dto.IndicatorDTO;
import com.health.usercenter.management.entity.SpecialDiseaseIndicator;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 专病指标监测服务接口
 */
public interface SpecialDiseaseIndicatorService {

    /**
     * 创建指标记录
     */
    SpecialDiseaseIndicator create(Long recordId, CreateIndicatorRequest request);

    /**
     * 批量创建指标记录
     */
    List<SpecialDiseaseIndicator> batchCreate(Long recordId, List<CreateIndicatorRequest> requests);

    /**
     * 根据ID获取指标记录
     */
    SpecialDiseaseIndicator getById(Long id);

    /**
     * 获取专病档案的指标记录列表
     */
    List<SpecialDiseaseIndicator> getByRecordId(Long recordId);

    /**
     * 分页获取专病档案的指标记录
     */
    Page<SpecialDiseaseIndicator> getByRecordId(Long recordId, int page, int size);

    /**
     * 获取异常指标列表
     */
    List<SpecialDiseaseIndicator> getAbnormalIndicators(Long recordId);

    /**
     * 获取最新指标列表
     */
    List<SpecialDiseaseIndicator> getLatestIndicators(Long recordId);

    /**
     * 获取指标趋势数据
     */
    List<Map<String, Object>> getIndicatorTrend(Long recordId, String indicatorCode, LocalDateTime start, LocalDateTime end);

    /**
     * 获取指标趋势数据(多指标)
     */
    Map<String, List<IndicatorDTO>> getIndicatorTrend(Long recordId, List<String> indicatorCodes, LocalDateTime start, LocalDateTime end);

    /**
     * 删除指标记录
     */
    void delete(Long id);

    /**
     * 获取专病档案的所有指标编码
     */
    List<String> getIndicatorCodes(Long recordId);
}
