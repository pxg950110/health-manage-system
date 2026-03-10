package com.health.support.metadata.service;

import com.health.support.metadata.entity.DiseaseDefinition;
import com.health.support.metadata.entity.DiseasePatient;
import com.health.support.metadata.entity.IndicatorDefinition;
import com.health.support.metadata.repository.DiseaseDefinitionRepository;
import com.health.support.metadata.repository.DiseasePatientRepository;
import com.health.support.metadata.repository.IndicatorDefinitionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 专病管理服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DiseaseManagementService {

    private final DiseaseDefinitionRepository diseaseDefinitionRepository;
    private final DiseasePatientRepository diseasePatientRepository;
    private final IndicatorDefinitionRepository indicatorDefinitionRepository;

    // ============================================================================
    // 专病定义相关
    // ============================================================================

    /**
     * 创建专病定义
     */
    @Transactional
    public DiseaseDefinition createDiseaseDefinition(DiseaseDefinition definition) {
        // 检查编码是否已存在
        if (diseaseDefinitionRepository.findByDiseaseCode(definition.getDiseaseCode()).isPresent()) {
            throw new RuntimeException("专病编码已存在: " + definition.getDiseaseCode());
        }
        return diseaseDefinitionRepository.save(definition);
    }

    /**
     * 更新专病定义
     */
    @Transactional
    public DiseaseDefinition updateDiseaseDefinition(Long id, DiseaseDefinition definition) {
        DiseaseDefinition existing = diseaseDefinitionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("专病定义不存在: " + id));

        existing.setDiseaseName(definition.getDiseaseName());
        existing.setIcd10Codes(definition.getIcd10Codes());
        existing.setCategory(definition.getCategory());
        existing.setDescription(definition.getDescription());
        existing.setInclusionCriteria(definition.getInclusionCriteria());
        existing.setExclusionCriteria(definition.getExclusionCriteria());
        existing.setStatus(definition.getStatus());

        return diseaseDefinitionRepository.save(existing);
    }

    /**
     * 根据ID获取专病定义
     */
    public DiseaseDefinition getDiseaseDefinition(Long id) {
        return diseaseDefinitionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("专病定义不存在: " + id));
    }

    /**
     * 根据编码获取专病定义
     */
    public DiseaseDefinition getDiseaseDefinitionByCode(String code) {
        return diseaseDefinitionRepository.findByDiseaseCode(code)
                .orElseThrow(() -> new RuntimeException("专病定义不存在: " + code));
    }

    /**
     * 获取所有活跃专病定义
     */
    public List<DiseaseDefinition> getActiveDiseaseDefinitions() {
        return diseaseDefinitionRepository.findActiveDiseases();
    }

    /**
     * 根据分类获取专病定义
     */
    public List<DiseaseDefinition> getDiseaseDefinitionsByCategory(String category) {
        return diseaseDefinitionRepository.findByCategory(category);
    }

    /**
     * 搜索专病定义
     */
    public List<DiseaseDefinition> searchDiseaseDefinitions(String keyword) {
        return diseaseDefinitionRepository.findByDiseaseNameContaining(keyword);
    }

    /**
     * 删除专病定义
     */
    @Transactional
    public void deleteDiseaseDefinition(Long id) {
        diseaseDefinitionRepository.deleteById(id);
    }

    // ============================================================================
    // 专病患者相关
    // ============================================================================

    /**
     * 患者入组
     */
    @Transactional
    public DiseasePatient enrollPatient(String empi, Long diseaseId, String stage, String severity, String riskLevel) {
        DiseaseDefinition disease = getDiseaseDefinition(diseaseId);

        // 检查患者是否已在组
        Optional<DiseasePatient> existing = diseasePatientRepository.findByEmpiAndDiseaseId(empi, diseaseId);
        if (existing.isPresent()) {
            DiseasePatient patient = existing.get();
            // 更新信息
            patient.setStage(stage);
            patient.setSeverity(severity);
            patient.setRiskLevel(riskLevel);
            patient.setStatus("active");
            patient.setLastVisitDate(LocalDate.now());
            return diseasePatientRepository.save(patient);
        }

        // 创建新入组记录
        DiseasePatient patient = new DiseasePatient();
        patient.setEmpi(empi);
        patient.setDiseaseId(diseaseId);
        patient.setEnrollmentDate(LocalDate.now());
        patient.setStage(stage);
        patient.setSeverity(severity);
        patient.setRiskLevel(riskLevel);
        patient.setStatus("active");
        patient.setLastVisitDate(LocalDate.now());

        return diseasePatientRepository.save(patient);
    }

    /**
     * 获取专病患者列表
     */
    public List<DiseasePatient> getDiseasePatients(Long diseaseId) {
        return diseasePatientRepository.findByDiseaseIdAndStatus(diseaseId, "active");
    }

    /**
     * 获取患者的专病列表
     */
    public List<DiseasePatient> getPatientDiseases(String empi) {
        return diseasePatientRepository.findByEmpi(empi);
    }

    /**
     * 根据风险等级获取患者
     */
    public List<DiseasePatient> getPatientsByRiskLevel(Long diseaseId, String riskLevel) {
        return diseasePatientRepository.findByDiseaseIdAndRiskLevel(diseaseId, riskLevel);
    }

    /**
     * 更新患者状态
     */
    @Transactional
    public DiseasePatient updatePatientStatus(Long id, String status) {
        DiseasePatient patient = diseasePatientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("专病患者记录不存在: " + id));
        patient.setStatus(status);
        return diseasePatientRepository.save(patient);
    }

    /**
     * 获取专病统计信息
     */
    public Map<String, Object> getDiseaseStatistics(Long diseaseId) {
        Map<String, Object> stats = new HashMap<>();

        Long totalPatients = diseasePatientRepository.countByDiseaseId(diseaseId);
        stats.put("totalPatients", totalPatients);

        // 按风险等级统计
        List<DiseasePatient> highRisk = diseasePatientRepository.findByDiseaseIdAndRiskLevel(diseaseId, "高");
        List<DiseasePatient> mediumRisk = diseasePatientRepository.findByDiseaseIdAndRiskLevel(diseaseId, "中");
        List<DiseasePatient> lowRisk = diseasePatientRepository.findByDiseaseIdAndRiskLevel(diseaseId, "低");

        stats.put("highRiskCount", highRisk.size());
        stats.put("mediumRiskCount", mediumRisk.size());
        stats.put("lowRiskCount", lowRisk.size());

        // 按严重程度统计
        List<DiseasePatient> severe = diseasePatientRepository.findByDiseaseIdAndSeverity(diseaseId, "重度");
        List<DiseasePatient> moderate = diseasePatientRepository.findByDiseaseIdAndSeverity(diseaseId, "中度");
        List<DiseasePatient> mild = diseasePatientRepository.findByDiseaseIdAndSeverity(diseaseId, "轻度");

        stats.put("severeCount", severe.size());
        stats.put("moderateCount", moderate.size());
        stats.put("mildCount", mild.size());

        return stats;
    }

    /**
     * 获取所有专病统计信息
     */
    public Map<String, Long> getAllDiseaseStatistics() {
        Map<String, Long> stats = new HashMap<>();
        List<Object[]> results = diseasePatientRepository.countPatientsByDisease();

        for (Object[] result : results) {
            Long diseaseId = (Long) result[0];
            Long count = (Long) result[1];
            DiseaseDefinition disease = diseaseDefinitionRepository.findById(diseaseId).orElse(null);
            if (disease != null) {
                stats.put(disease.getDiseaseName(), count);
            }
        }

        return stats;
    }

    // ============================================================================
    // 指标定义相关
    // ============================================================================

    /**
     * 创建指标定义
     */
    @Transactional
    public IndicatorDefinition createIndicatorDefinition(IndicatorDefinition indicator) {
        // 检查编码是否已存在
        if (indicatorDefinitionRepository.findByIndicatorCode(indicator.getIndicatorCode()).isPresent()) {
            throw new RuntimeException("指标编码已存在: " + indicator.getIndicatorCode());
        }
        return indicatorDefinitionRepository.save(indicator);
    }

    /**
     * 根据专病ID获取指标列表
     */
    public List<IndicatorDefinition> getIndicatorsByDisease(Long diseaseId) {
        return indicatorDefinitionRepository.findByDiseaseId(diseaseId);
    }

    /**
     * 根据指标类型获取指标列表
     */
    public List<IndicatorDefinition> getIndicatorsByType(String indicatorType) {
        return indicatorDefinitionRepository.findByIndicatorType(indicatorType);
    }

    /**
     * 根据专病ID和指标类型获取指标列表
     */
    public List<IndicatorDefinition> getIndicatorsByDiseaseAndType(Long diseaseId, String indicatorType) {
        return indicatorDefinitionRepository.findByDiseaseIdAndIndicatorType(diseaseId, indicatorType);
    }

    /**
     * 更新指标定义
     */
    @Transactional
    public IndicatorDefinition updateIndicatorDefinition(Long id, IndicatorDefinition indicator) {
        IndicatorDefinition existing = indicatorDefinitionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("指标定义不存在: " + id));

        existing.setIndicatorName(indicator.getIndicatorName());
        existing.setIndicatorType(indicator.getIndicatorType());
        existing.setDataSource(indicator.getDataSource());
        existing.setCalculationFormula(indicator.getCalculationFormula());
        existing.setUnit(indicator.getUnit());
        existing.setReferenceRange(indicator.getReferenceRange());
        existing.setDescription(indicator.getDescription());
        existing.setCategory(indicator.getCategory());

        return indicatorDefinitionRepository.save(existing);
    }

    /**
     * 删除指标定义
     */
    @Transactional
    public void deleteIndicatorDefinition(Long id) {
        indicatorDefinitionRepository.deleteById(id);
    }
}
