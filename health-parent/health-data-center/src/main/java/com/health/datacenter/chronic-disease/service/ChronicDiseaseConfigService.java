package com.health.datacenter.chronicdisease.service;

import com.health.common.dto.PageResult;
import com.health.datacenter.chronicdisease.dto.*;
import com.health.datacenter.chronicdisease.entity.ChronicDiseaseConfig;

import java.util.List;

/**
 * 专病配置服务接口
 */
public interface ChronicDiseaseConfigService {

    // ========== 配置管理 ==========

    /**
     * 获取配置列表
     */
    PageResult<ChronicDiseaseConfigDTO> listConfigs(String keyword, String status, int page, int pageSize);

    /**
     * 获取配置详情
     */
    ChronicDiseaseConfigDTO getConfig(String configId);

    /**
     * 通过代码获取配置
     */
    ChronicDiseaseConfigDTO getConfigByCode(String code);

    /**
     * 创建配置
     */
    ChronicDiseaseConfigDTO createConfig(CreateChronicDiseaseConfigRequest request, String operator);

    /**
     * 更新配置
     */
    ChronicDiseaseConfigDTO updateConfig(String configId, UpdateChronicDiseaseConfigRequest request, String operator);

    /**
     * 删除配置
     */
    void deleteConfig(String configId);

    /**
     * 发布配置
     */
    ChronicDiseaseConfigDTO publishConfig(String configId, String operator);

    /**
     * 归档配置
     */
    ChronicDiseaseConfigDTO archiveConfig(String configId, String operator);

    /**
     * 复制配置
     */
    ChronicDiseaseConfigDTO duplicateConfig(String configId, String newName, String operator);

    // ========== 专病列表 ==========

    /**
     * 获取专病列表（含患者统计）
     */
    List<DiseaseListItemDTO> getDiseaseList();

    /**
     * 获取仪表盘数据
     */
    DashboardDataDTO getDashboardData(String diseaseId);

    /**
     * 获取统计数据
     */
    ResearchSummaryDTO getStatistics(String diseaseId, String period);

    // ========== 验证 ==========

    /**
     * 验证代码唯一性
     */
    boolean validateCode(String code, String excludeId);

    // ========== 版本管理 ==========

    /**
     * 获取版本历史
     */
    List<ConfigVersionDTO> getVersionHistory(String configId);

    /**
     * 回滚到指定版本
     */
    ChronicDiseaseConfigDTO rollback(String configId, String version, String operator);

    /**
     * 切换状态（发布 ↔ 归档）
     */
    ChronicDiseaseConfigDTO toggleStatus(String configId, String operator);

    /**
     * 版本历史 DTO
     */
    record ConfigVersionDTO(
        String version,
        String changes,
        String changedBy,
        String changedAt,
        String status
    ) {}
}
