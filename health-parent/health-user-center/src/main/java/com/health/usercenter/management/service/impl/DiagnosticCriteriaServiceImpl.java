package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.specialdisease.CreateDiagnosticCriteriaRequest;
import com.health.usercenter.management.dto.specialdisease.UpdateDiagnosticCriteriaRequest;
import com.health.usercenter.management.entity.DiagnosticCriteria;
import com.health.usercenter.management.repository.DiagnosticCriteriaRepository;
import com.health.usercenter.management.service.DiagnosticCriteriaService;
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
 * 诊断标准服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DiagnosticCriteriaServiceImpl implements DiagnosticCriteriaService {

    private final DiagnosticCriteriaRepository diagnosticCriteriaRepository;

    @Override
    @Transactional
    public DiagnosticCriteria create(CreateDiagnosticCriteriaRequest request) {
        // 检查编码是否已存在
        if (diagnosticCriteriaRepository.existsByCriteriaCode(request.getCriteriaCode())) {
            throw new RuntimeException("标准编码已存在: " + request.getCriteriaCode());
        }

        DiagnosticCriteria criteria = new DiagnosticCriteria();
        criteria.setDiseaseTypeId(request.getDiseaseTypeId());
        criteria.setCriteriaCode(request.getCriteriaCode());
        criteria.setCriteriaName(request.getCriteriaName());
        criteria.setCriteriaType(request.getCriteriaType());
        criteria.setDescription(request.getDescription());
        criteria.setConditions(request.getConditions());
        criteria.setPriority(request.getPriority());
        criteria.setIsRequired(request.getIsRequired());
        criteria.setStatus("active");

        criteria = diagnosticCriteriaRepository.save(criteria);
        log.info("创建诊断标准成功: id={}, code={}", criteria.getId(), criteria.getCriteriaCode());
        return criteria;
    }

    @Override
    @Transactional
    public DiagnosticCriteria update(Long id, UpdateDiagnosticCriteriaRequest request) {
        DiagnosticCriteria existing = getById(id);

        if (request.getCriteriaName() != null) {
            existing.setCriteriaName(request.getCriteriaName());
        }
        if (request.getCriteriaType() != null) {
            existing.setCriteriaType(request.getCriteriaType());
        }
        if (request.getDescription() != null) {
            existing.setDescription(request.getDescription());
        }
        if (request.getConditions() != null) {
            existing.setConditions(request.getConditions());
        }
        if (request.getPriority() != null) {
            existing.setPriority(request.getPriority());
        }
        if (request.getIsRequired() != null) {
            existing.setIsRequired(request.getIsRequired());
        }
        if (request.getStatus() != null) {
            existing.setStatus(request.getStatus());
        }

        existing = diagnosticCriteriaRepository.save(existing);
        log.info("更新诊断标准成功: id={}", id);
        return existing;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        DiagnosticCriteria criteria = getById(id);
        diagnosticCriteriaRepository.delete(criteria);
        log.info("删除诊断标准成功: id={}", id);
    }

    @Override
    public DiagnosticCriteria getById(Long id) {
        return diagnosticCriteriaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("诊断标准不存在: " + id));
    }

    @Override
    public DiagnosticCriteria getByCode(String criteriaCode) {
        return diagnosticCriteriaRepository.findByCriteriaCode(criteriaCode)
            .orElseThrow(() -> new RuntimeException("诊断标准不存在: " + criteriaCode));
    }

    @Override
    public List<DiagnosticCriteria> getAll() {
        return diagnosticCriteriaRepository.findAll(Sort.by(Sort.Direction.ASC, "priority"));
    }

    @Override
    public List<DiagnosticCriteria> getByDiseaseTypeId(Long diseaseTypeId) {
        return diagnosticCriteriaRepository.findByDiseaseTypeIdAndStatusOrderByPriorityAsc(diseaseTypeId, "active");
    }

    @Override
    public List<DiagnosticCriteria> getByDiseaseTypeIdAndCriteriaType(Long diseaseTypeId, String criteriaType) {
        return diagnosticCriteriaRepository.findByDiseaseTypeIdAndCriteriaType(diseaseTypeId, criteriaType);
    }

    @Override
    public List<DiagnosticCriteria> getRequiredCriteria(Long diseaseTypeId) {
        return diagnosticCriteriaRepository.findRequiredCriteriaByDiseaseTypeId(diseaseTypeId);
    }

    @Override
    public Page<DiagnosticCriteria> search(int page, int size, Long diseaseTypeId, String criteriaType, String status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "priority"));

        Specification<DiagnosticCriteria> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (diseaseTypeId != null) {
                predicates.add(cb.equal(root.get("diseaseTypeId"), diseaseTypeId));
            }
            if (criteriaType != null && !criteriaType.trim().isEmpty()) {
                predicates.add(cb.equal(root.get("criteriaType"), criteriaType));
            }
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return diagnosticCriteriaRepository.findAll(spec, pageable);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, String status) {
        DiagnosticCriteria criteria = getById(id);
        criteria.setStatus(status);
        diagnosticCriteriaRepository.save(criteria);
        log.info("更新诊断标准状态成功: id={}, status={}", id, status);
    }
}
