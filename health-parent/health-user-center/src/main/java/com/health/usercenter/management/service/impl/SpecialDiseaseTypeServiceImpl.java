package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.entity.SpecialDiseaseType;
import com.health.usercenter.management.repository.SpecialDiseaseTypeRepository;
import com.health.usercenter.management.service.SpecialDiseaseTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 专病类型配置服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SpecialDiseaseTypeServiceImpl implements SpecialDiseaseTypeService {

    private final SpecialDiseaseTypeRepository specialDiseaseTypeRepository;

    @Override
    @Transactional
    public SpecialDiseaseType create(SpecialDiseaseType type) {
        // 检查编码是否已存在
        if (specialDiseaseTypeRepository.existsByDiseaseCode(type.getDiseaseCode())) {
            throw new RuntimeException("专病编码已存在: " + type.getDiseaseCode());
        }

        type = specialDiseaseTypeRepository.save(type);
        log.info("创建专病类型成功: id={}, code={}", type.getId(), type.getDiseaseCode());
        return type;
    }

    @Override
    public SpecialDiseaseType getById(Long id) {
        return specialDiseaseTypeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("专病类型不存在: " + id));
    }

    @Override
    public SpecialDiseaseType getByCode(String diseaseCode) {
        return specialDiseaseTypeRepository.findByDiseaseCode(diseaseCode)
            .orElseThrow(() -> new RuntimeException("专病类型不存在: " + diseaseCode));
    }

    @Override
    @Transactional
    public SpecialDiseaseType update(Long id, SpecialDiseaseType type) {
        SpecialDiseaseType existing = getById(id);

        // 检查编码是否与其他记录冲突
        if (type.getDiseaseCode() != null && !type.getDiseaseCode().equals(existing.getDiseaseCode())) {
            if (specialDiseaseTypeRepository.existsByDiseaseCodeAndIdNot(type.getDiseaseCode(), id)) {
                throw new RuntimeException("专病编码已存在: " + type.getDiseaseCode());
            }
            existing.setDiseaseCode(type.getDiseaseCode());
        }

        // 更新字段
        if (type.getDiseaseName() != null) existing.setDiseaseName(type.getDiseaseName());
        if (type.getIcd10Codes() != null) existing.setIcd10Codes(type.getIcd10Codes());
        if (type.getCategory() != null) existing.setCategory(type.getCategory());
        if (type.getDescription() != null) existing.setDescription(type.getDescription());
        if (type.getInclusionCriteria() != null) existing.setInclusionCriteria(type.getInclusionCriteria());
        if (type.getExclusionCriteria() != null) existing.setExclusionCriteria(type.getExclusionCriteria());
        if (type.getAssessmentTemplate() != null) existing.setAssessmentTemplate(type.getAssessmentTemplate());
        if (type.getCoreIndicators() != null) existing.setCoreIndicators(type.getCoreIndicators());
        if (type.getFollowUpTemplateId() != null) existing.setFollowUpTemplateId(type.getFollowUpTemplateId());
        if (type.getRiskAssessmentRules() != null) existing.setRiskAssessmentRules(type.getRiskAssessmentRules());
        if (type.getManagementGuidelines() != null) existing.setManagementGuidelines(type.getManagementGuidelines());
        if (type.getIcon() != null) existing.setIcon(type.getIcon());
        if (type.getColor() != null) existing.setColor(type.getColor());
        if (type.getSortOrder() != null) existing.setSortOrder(type.getSortOrder());

        existing = specialDiseaseTypeRepository.save(existing);
        log.info("更新专病类型成功: id={}", id);
        return existing;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SpecialDiseaseType type = getById(id);
        specialDiseaseTypeRepository.delete(type);
        log.info("删除专病类型成功: id={}", id);
    }

    @Override
    public List<SpecialDiseaseType> getActiveList() {
        return specialDiseaseTypeRepository.findByStatusOrderBySortOrderAsc("active");
    }

    @Override
    public List<SpecialDiseaseType> getByCategory(String category) {
        return specialDiseaseTypeRepository.findByCategoryAndStatusOrderBySortOrderAsc(category, "active");
    }

    @Override
    public Page<SpecialDiseaseType> search(int page, int size, String diseaseName, String category, String status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "sortOrder"));

        Specification<SpecialDiseaseType> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (diseaseName != null && !diseaseName.trim().isEmpty()) {
                predicates.add(cb.like(root.get("diseaseName"), "%" + diseaseName.trim() + "%"));
            }
            if (category != null && !category.trim().isEmpty()) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return specialDiseaseTypeRepository.findAll(spec, pageable);
    }

    @Override
    public List<String> getAllCategories() {
        return specialDiseaseTypeRepository.findAllCategories("active");
    }

    @Override
    @Transactional
    public void updateStatus(Long id, String status) {
        SpecialDiseaseType type = getById(id);
        type.setStatus(status);
        specialDiseaseTypeRepository.save(type);
        log.info("更新专病类型状态成功: id={}, status={}", id, status);
    }
}
