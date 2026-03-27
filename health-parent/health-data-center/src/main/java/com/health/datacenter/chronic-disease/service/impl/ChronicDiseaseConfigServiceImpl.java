package com.health.datacenter.chronicdisease.service.impl;

import com.health.common.context.UserContext;
import com.health.common.dto.PageResult;
import com.health.common.exception.BusinessException;
import com.health.datacenter.chronicdisease.dto.*;
import com.health.datacenter.chronicdisease.entity.ChronicDiseaseConfig;
import com.health.datacenter.chronicdisease.entity.PatientChronicDiseaseRecord;
import com.health.datacenter.chronicdisease.repository.ChronicDiseaseConfigRepository;
import com.health.datacenter.chronicdisease.repository.PatientChronicDiseaseRecordRepository;
import com.health.datacenter.chronicdisease.service.ChronicDiseaseConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 专病配置服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChronicDiseaseConfigServiceImpl implements ChronicDiseaseConfigService {

    private final ChronicDiseaseConfigRepository configRepository;
    private final PatientChronicDiseaseRecordRepository patientRecordRepository;

    @Override
    public PageResult<ChronicDiseaseConfigDTO> listConfigs(String keyword, String status, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));

        ChronicDiseaseConfig.ConfigStatus configStatus = null;
        if (status != null && !status.isEmpty() && !"all".equals(status)) {
            try {
                configStatus = ChronicDiseaseConfig.ConfigStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("Invalid status: {}", status);
            }
        }

        Page<ChronicDiseaseConfig> configPage = configRepository.searchConfigs(keyword, configStatus, pageable);

        List<ChronicDiseaseConfigDTO> dtos = configPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new PageResult<>(dtos, Long.valueOf(configPage.getTotalElements()), page, pageSize);
    }

    @Override
    public ChronicDiseaseConfigDTO getConfig(String configId) {
        ChronicDiseaseConfig config = configRepository.findByConfigId(configId)
                .orElseThrow(() -> new BusinessException("配置不存在: " + configId));
        return convertToDTO(config);
    }

    @Override
    public ChronicDiseaseConfigDTO getConfigByCode(String code) {
        ChronicDiseaseConfig config = configRepository.findByCode(code)
                .orElseThrow(() -> new BusinessException("配置不存在: " + code));
        return convertToDTO(config);
    }

    @Override
    @Transactional
    public ChronicDiseaseConfigDTO createConfig(CreateChronicDiseaseConfigRequest request, String operator) {
        // 验证代码唯一性
        if (configRepository.existsByCode(request.getCode())) {
            throw new BusinessException("专病代码已存在: " + request.getCode());
        }

        ChronicDiseaseConfig config = new ChronicDiseaseConfig();
        config.setConfigId(generateConfigId());
        config.setName(request.getName());
        config.setCode(request.getCode());
        config.setDescription(request.getDescription());
        config.setIcon(request.getIcon());
        config.setColor(request.getColor());
        config.setCdrBindings(request.getCdrBindings());
        config.setIndicators(request.getIndicators());
        config.setPatientIdentification(request.getPatientIdentification());
        config.setRiskStratification(request.getRiskStratification());
        config.setComponents(request.getComponents());
        config.setStatus(ChronicDiseaseConfig.ConfigStatus.DRAFT);
        config.setVersion("1.0.0");
        config.setCreatedBy(operator);

        config = configRepository.save(config);
        log.info("创建专病配置成功: {}", config.getConfigId());

        return convertToDTO(config);
    }

    @Override
    @Transactional
    public ChronicDiseaseConfigDTO updateConfig(String configId, UpdateChronicDiseaseConfigRequest request, String operator) {
        ChronicDiseaseConfig config = configRepository.findByConfigId(configId)
                .orElseThrow(() -> new BusinessException("配置不存在: " + configId));

        // 已发布的配置不能直接修改
        if (config.getStatus() == ChronicDiseaseConfig.ConfigStatus.PUBLISHED) {
            throw new BusinessException("已发布的配置不能直接修改，请先复制或创建新版本");
        }

        if (request.getName() != null) {
            config.setName(request.getName());
        }
        if (request.getDescription() != null) {
            config.setDescription(request.getDescription());
        }
        if (request.getIcon() != null) {
            config.setIcon(request.getIcon());
        }
        if (request.getColor() != null) {
            config.setColor(request.getColor());
        }
        if (request.getCdrBindings() != null) {
            config.setCdrBindings(request.getCdrBindings());
        }
        if (request.getIndicators() != null) {
            config.setIndicators(request.getIndicators());
        }
        if (request.getPatientIdentification() != null) {
            config.setPatientIdentification(request.getPatientIdentification());
        }
        if (request.getRiskStratification() != null) {
            config.setRiskStratification(request.getRiskStratification());
        }
        if (request.getComponents() != null) {
            config.setComponents(request.getComponents());
        }

        config.setUpdatedBy(operator);
        config = configRepository.save(config);
        log.info("更新专病配置成功: {}", configId);

        return convertToDTO(config);
    }

    @Override
    @Transactional
    public void deleteConfig(String configId) {
        ChronicDiseaseConfig config = configRepository.findByConfigId(configId)
                .orElseThrow(() -> new BusinessException("配置不存在: " + configId));

        // 已发布的配置不能删除
        if (config.getStatus() == ChronicDiseaseConfig.ConfigStatus.PUBLISHED) {
            throw new BusinessException("已发布的配置不能删除");
        }

        configRepository.delete(config);
        log.info("删除专病配置成功: {}", configId);
    }

    @Override
    @Transactional
    public ChronicDiseaseConfigDTO publishConfig(String configId, String operator) {
        ChronicDiseaseConfig config = configRepository.findByConfigId(configId)
                .orElseThrow(() -> new BusinessException("配置不存在: " + configId));

        // 验证配置完整性
        validateConfigForPublish(config);

        config.setStatus(ChronicDiseaseConfig.ConfigStatus.PUBLISHED);
        config.setUpdatedBy(operator);
        config = configRepository.save(config);

        log.info("发布专病配置成功: {}", configId);
        return convertToDTO(config);
    }

    @Override
    @Transactional
    public ChronicDiseaseConfigDTO archiveConfig(String configId, String operator) {
        ChronicDiseaseConfig config = configRepository.findByConfigId(configId)
                .orElseThrow(() -> new BusinessException("配置不存在: " + configId));

        config.setStatus(ChronicDiseaseConfig.ConfigStatus.ARCHIVED);
        config.setUpdatedBy(operator);
        config = configRepository.save(config);

        log.info("归档专病配置成功: {}", configId);
        return convertToDTO(config);
    }

    @Override
    @Transactional
    public ChronicDiseaseConfigDTO toggleStatus(String configId, String operator) {
        ChronicDiseaseConfig config = configRepository.findByConfigId(configId)
                .orElseThrow(() -> new BusinessException("配置不存在: " + configId));

        ChronicDiseaseConfig.ConfigStatus currentStatus = config.getStatus();
        ChronicDiseaseConfig.ConfigStatus newStatus;

        // 状态切换逻辑：published ↔ archived
        if (currentStatus == ChronicDiseaseConfig.ConfigStatus.PUBLISHED) {
            newStatus = ChronicDiseaseConfig.ConfigStatus.ARCHIVED;
        } else if (currentStatus == ChronicDiseaseConfig.ConfigStatus.ARCHIVED) {
            newStatus = ChronicDiseaseConfig.ConfigStatus.PUBLISHED;
        } else {
            // draft 状态不允许直接切换，需先发布
            throw new BusinessException("草稿状态需先发布才能切换");
        }

        config.setStatus(newStatus);
        config.setUpdatedBy(operator);
        config = configRepository.save(config);

        log.info("切换专病配置状态成功: {} -> {}", configId, newStatus);
        return convertToDTO(config);
    }

    @Override
    @Transactional
    public ChronicDiseaseConfigDTO duplicateConfig(String configId, String newName, String operator) {
        ChronicDiseaseConfig source = configRepository.findByConfigId(configId)
                .orElseThrow(() -> new BusinessException("配置不存在: " + configId));

        ChronicDiseaseConfig newConfig = new ChronicDiseaseConfig();
        newConfig.setConfigId(generateConfigId());
        newConfig.setName(newName != null ? newName : source.getName() + " (副本)");
        newConfig.setCode(source.getCode() + "_copy_" + System.currentTimeMillis());
        newConfig.setDescription(source.getDescription());
        newConfig.setIcon(source.getIcon());
        newConfig.setColor(source.getColor());
        newConfig.setCdrBindings(source.getCdrBindings());
        newConfig.setIndicators(source.getIndicators());
        newConfig.setPatientIdentification(source.getPatientIdentification());
        newConfig.setRiskStratification(source.getRiskStratification());
        newConfig.setComponents(source.getComponents());
        newConfig.setStatus(ChronicDiseaseConfig.ConfigStatus.DRAFT);
        newConfig.setVersion("1.0.0");
        newConfig.setCreatedBy(operator);

        newConfig = configRepository.save(newConfig);
        log.info("复制专病配置成功: {} -> {}", configId, newConfig.getConfigId());

        return convertToDTO(newConfig);
    }

    @Override
    public List<DiseaseListItemDTO> getDiseaseList() {
        List<ChronicDiseaseConfig> publishedConfigs = configRepository.findPublishedConfigs();

        return publishedConfigs.stream().map(config -> {
            DiseaseListItemDTO item = new DiseaseListItemDTO();
            item.setId(config.getConfigId());
            item.setName(config.getName());
            item.setCode(config.getCode());
            item.setIcon(config.getIcon());
            item.setColor(config.getColor());
            item.setDescription(config.getDescription());
            item.setStatus(config.getStatus().name());

            // 获取患者统计
            Long patientCount = patientRecordRepository.countByDiseaseCode(config.getCode());
            item.setPatientCount(patientCount);

            // 获取风险分布
            List<Object[]> riskStats = patientRecordRepository.countByRiskLevel(config.getCode());
            Map<String, Long> riskDistribution = new HashMap<>();
            for (Object[] row : riskStats) {
                PatientChronicDiseaseRecord.RiskLevel level = (PatientChronicDiseaseRecord.RiskLevel) row[0];
                Long count = (Long) row[1];
                riskDistribution.put(level.name().toLowerCase(), count);
            }
            item.setRiskDistribution(riskDistribution);

            // 获取关键指标
            if (config.getIndicators() != null) {
                List<String> keyIndicators = config.getIndicators().stream()
                        .limit(5)
                        .map(ChronicDiseaseConfig.IndicatorDefinition::getName)
                        .collect(Collectors.toList());
                item.setKeyIndicators(keyIndicators);
            }

            return item;
        }).collect(Collectors.toList());
    }

    @Override
    public DashboardDataDTO getDashboardData(String diseaseId) {
        ChronicDiseaseConfig config = configRepository.findByConfigId(diseaseId)
                .orElseThrow(() -> new BusinessException("配置不存在: " + diseaseId));

        DashboardDataDTO dashboard = new DashboardDataDTO();
        dashboard.setConfig(convertToDTO(config));

        // 统计汇总
        StatisticsSummary stats = new StatisticsSummary();
        stats.setTotalPatients(patientRecordRepository.countByDiseaseCode(config.getCode()));

        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        stats.setNewPatientsThisMonth(patientRecordRepository.countNewPatients(config.getCode(), monthStart));

        List<Object[]> riskStats = patientRecordRepository.countByRiskLevel(config.getCode());
        Map<String, Long> riskMap = riskStats.stream()
                .collect(Collectors.toMap(
                        row -> ((PatientChronicDiseaseRecord.RiskLevel) row[0]).name(),
                        row -> (Long) row[1]
                ));
        stats.setHighRiskCount(riskMap.getOrDefault("HIGH", 0L));

        // 待随访数量
        String today = LocalDateTime.now().toLocalDate().toString();
        List<PatientChronicDiseaseRecord> duePatients = patientRecordRepository.findOverdueFollowUpPatients(config.getCode(), today);
        stats.setPendingFollowUp((long) duePatients.size());

        dashboard.setStatistics(stats);

        return dashboard;
    }

    @Override
    public ResearchSummaryDTO getStatistics(String diseaseId, String period) {
        // TODO: 实现科研统计
        ResearchSummaryDTO summary = new ResearchSummaryDTO();
        summary.setDiseaseId(diseaseId);
        return summary;
    }

    @Override
    public boolean validateCode(String code, String excludeId) {
        if (excludeId != null && !excludeId.isEmpty()) {
            return !configRepository.existsByCodeAndExcludeId(code, excludeId);
        }
        return !configRepository.existsByCode(code);
    }

    @Override
    public List<ConfigVersionDTO> getVersionHistory(String configId) {
        // TODO: 实现版本历史
        return new ArrayList<>();
    }

    @Override
    @Transactional
    public ChronicDiseaseConfigDTO rollback(String configId, String version, String operator) {
        // TODO: 实现版本回滚
        throw new BusinessException("版本回滚功能暂未实现");
    }

    // ========== 私有方法 ==========

    private String generateConfigId() {
        return "CDC" + System.currentTimeMillis() + String.format("%04d", new Random().nextInt(10000));
    }

    private void validateConfigForPublish(ChronicDiseaseConfig config) {
        if (config.getName() == null || config.getName().isEmpty()) {
            throw new BusinessException("专病名称不能为空");
        }
        if (config.getCdrBindings() == null || config.getCdrBindings().isEmpty()) {
            throw new BusinessException("CDR数据绑定不能为空");
        }
        if (config.getPatientIdentification() == null) {
            throw new BusinessException("患者识别规则不能为空");
        }
    }

    private ChronicDiseaseConfigDTO convertToDTO(ChronicDiseaseConfig config) {
        ChronicDiseaseConfigDTO dto = new ChronicDiseaseConfigDTO();
        dto.setId(config.getConfigId());
        dto.setName(config.getName());
        dto.setCode(config.getCode());
        dto.setDescription(config.getDescription());
        dto.setIcon(config.getIcon());
        dto.setColor(config.getColor());
        dto.setCdrBindings(config.getCdrBindings());
        dto.setIndicators(config.getIndicators());
        dto.setPatientIdentification(config.getPatientIdentification());
        dto.setRiskStratification(config.getRiskStratification());
        dto.setComponents(config.getComponents());
        dto.setStatus(config.getStatus().name());
        dto.setVersion(config.getVersion());
        dto.setCreatedAt(config.getCreatedAt());
        dto.setUpdatedAt(config.getUpdatedAt());
        dto.setCreatedBy(config.getCreatedBy());
        dto.setUpdatedBy(config.getUpdatedBy());
        return dto;
    }
}
