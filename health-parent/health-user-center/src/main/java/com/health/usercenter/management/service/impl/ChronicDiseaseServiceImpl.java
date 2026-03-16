package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.entity.ChronicDiseaseRecord;
import com.health.usercenter.management.entity.DiseaseType;
import com.health.usercenter.management.entity.FollowUpRecord;
import com.health.usercenter.management.entity.Patient;
import com.health.usercenter.management.repository.ChronicDiseaseRecordRepository;
import com.health.usercenter.management.repository.DiseaseTypeRepository;
import com.health.usercenter.management.repository.FollowUpRecordRepository;
import com.health.usercenter.management.repository.PatientRepository;
import com.health.usercenter.management.service.ChronicDiseaseService;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 慢病管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChronicDiseaseServiceImpl implements ChronicDiseaseService {

    private final ChronicDiseaseRecordRepository chronicRecordRepository;
    private final FollowUpRecordRepository followUpRecordRepository;
    private final DiseaseTypeRepository diseaseTypeRepository;
    private final PatientRepository patientRepository;

    @Override
    @Transactional
    public ChronicDiseaseRecord create(ChronicDiseaseRecord record) {
        if (record.getFollowUpFrequency() == null) {
            record.setFollowUpFrequency(30);
        }
        if (record.getStatus() == null) {
            record.setStatus("active");
        }
        if (record.getFollowUpCount() == null) {
            record.setFollowUpCount(0);
        }
        record = chronicRecordRepository.save(record);
        log.info("创建慢病档案成功: id={}, patientId={}", record.getId(), record.getPatientId());
        return record;
    }

    @Override
    public ChronicDiseaseRecord getById(Long id) {
        return chronicRecordRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("慢病档案不存在: " + id));
    }

    @Override
    @Transactional
    public ChronicDiseaseRecord update(Long id, ChronicDiseaseRecord updates) {
        ChronicDiseaseRecord record = getById(id);
        
        if (updates.getDiseaseName() != null) record.setDiseaseName(updates.getDiseaseName());
        if (updates.getDiagnosisDate() != null) record.setDiagnosisDate(updates.getDiagnosisDate());
        if (updates.getDiagnosisHospital() != null) record.setDiagnosisHospital(updates.getDiagnosisHospital());
        if (updates.getSeverity() != null) record.setSeverity(updates.getSeverity());
        if (updates.getStage() != null) record.setStage(updates.getStage());
        if (updates.getManagementPlan() != null) record.setManagementPlan(updates.getManagementPlan());
        if (updates.getFollowUpFrequency() != null) record.setFollowUpFrequency(updates.getFollowUpFrequency());
        if (updates.getNextFollowUp() != null) record.setNextFollowUp(updates.getNextFollowUp());
        
        record = chronicRecordRepository.save(record);
        log.info("更新慢病档案成功: id={}", id);
        return record;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ChronicDiseaseRecord record = getById(id);
        chronicRecordRepository.delete(record);
        log.info("删除慢病档案成功: id={}", id);
    }

    @Override
    public List<ChronicDiseaseRecord> getByPatientId(Long patientId) {
        return chronicRecordRepository.findByPatientId(patientId);
    }

    @Override
    public Page<ChronicDiseaseRecord> search(int page, int size, Long patientId, String patientName,
                                              String diseaseName, String diseaseCategory, String status,
                                              String severity, Boolean hasFollowUpDue) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<ChronicDiseaseRecord> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (patientId != null) {
                predicates.add(cb.equal(root.get("patientId"), patientId));
            }
            if (patientName != null && !patientName.trim().isEmpty()) {
                predicates.add(cb.like(root.get("patientName"), "%" + patientName.trim() + "%"));
            }
            if (diseaseName != null && !diseaseName.trim().isEmpty()) {
                predicates.add(cb.like(root.get("diseaseName"), "%" + diseaseName.trim() + "%"));
            }
            if (diseaseCategory != null && !diseaseCategory.trim().isEmpty()) {
                predicates.add(cb.equal(root.get("diseaseCategory"), diseaseCategory));
            }
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (severity != null && !severity.isEmpty()) {
                predicates.add(cb.equal(root.get("severity"), severity));
            }
            if (Boolean.TRUE.equals(hasFollowUpDue)) {
                LocalDate today = LocalDate.now();
                LocalDate dueDate = today.plusDays(7);
                predicates.add(cb.isNotNull(root.get("nextFollowUp")));
                predicates.add(cb.lessThanOrEqualTo(root.get("nextFollowUp"), dueDate));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<ChronicDiseaseRecord> result = chronicRecordRepository.findAll(spec, pageable);

        // 填充患者信息
        fillPatientInfo(result.getContent());

        return result;
    }

    /**
     * 填充患者信息到慢病记录列表
     */
    private void fillPatientInfo(List<ChronicDiseaseRecord> records) {
        if (records == null || records.isEmpty()) {
            return;
        }

        // 收集需要查询的患者ID
        Set<Long> patientIds = records.stream()
            .map(ChronicDiseaseRecord::getPatientId)
            .filter(id -> id != null)
            .collect(Collectors.toSet());

        if (patientIds.isEmpty()) {
            return;
        }

        // 批量查询患者信息
        List<Patient> patients = patientRepository.findAllById(patientIds);
        Map<Long, Patient> patientMap = patients.stream()
            .collect(Collectors.toMap(Patient::getId, Function.identity()));

        // 填充患者信息
        for (ChronicDiseaseRecord record : records) {
            if (record.getPatientId() != null) {
                Patient patient = patientMap.get(record.getPatientId());
                if (patient != null) {
                    // 只有当字段为空时才填充
                    if (record.getPatientName() == null || record.getPatientName().isEmpty()) {
                        record.setPatientName(patient.getName());
                    }
                    if (record.getPatientNo() == null || record.getPatientNo().isEmpty()) {
                        record.setPatientNo(patient.getPatientNo());
                    }
                }
            }
        }
    }

    @Override
    @Transactional
    public void updateStatus(Long id, String status) {
        ChronicDiseaseRecord record = getById(id);
        record.setStatus(status);
        chronicRecordRepository.save(record);
        log.info("更新慢病状态成功: id={}, status={}", id, status);
    }

    @Override
    @Transactional
    public void updateFollowUpPlan(Long id, LocalDate nextFollowUp, Integer followUpFrequency) {
        ChronicDiseaseRecord record = getById(id);
        if (nextFollowUp != null) {
            record.setNextFollowUp(nextFollowUp);
        }
        if (followUpFrequency != null) {
            record.setFollowUpFrequency(followUpFrequency);
        }
        chronicRecordRepository.save(record);
        log.info("更新随访计划成功: id={}", id);
    }

    @Override
    public List<ChronicDiseaseRecord> getPendingFollowUps(int days) {
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(days);
        return chronicRecordRepository.findUpcomingFollowUps(start, end);
    }

    @Override
    @Transactional
    public FollowUpRecord createFollowUp(Long chronicId, FollowUpRecord followUp) {
        ChronicDiseaseRecord chronic = getById(chronicId);
        
        followUp.setChronicRecordId(chronicId);
        followUp.setPatientId(chronic.getPatientId());
        followUp = followUpRecordRepository.save(followUp);
        
        // 更新下次随访日期
        if (chronic.getFollowUpFrequency() != null) {
            chronic.setNextFollowUp(LocalDate.now().plusDays(chronic.getFollowUpFrequency()));
            chronicRecordRepository.save(chronic);
        }
        
        log.info("创建随访记录成功: chronicId={}, followUpId={}", chronicId, followUp.getId());
        return followUp;
    }

    @Override
    public List<FollowUpRecord> getFollowUps(Long chronicId) {
        return followUpRecordRepository.findByChronicRecordIdOrderByFollowUpDateDesc(chronicId);
    }

    @Override
    public List<FollowUpRecord> getPatientFollowUps(Long patientId) {
        return followUpRecordRepository.findByPatientIdOrderByFollowUpDateDesc(patientId);
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("total", chronicRecordRepository.count());
        stats.put("active", chronicRecordRepository.countByStatus("active"));
        stats.put("stable", chronicRecordRepository.countByStatus("stable"));
        stats.put("controlled", chronicRecordRepository.countByStatus("controlled"));
        stats.put("worsening", chronicRecordRepository.countByStatus("worsening"));
        stats.put("activePatients", chronicRecordRepository.countDistinctActivePatients());
        
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(7);
        stats.put("pendingFollowUp", (long) chronicRecordRepository.findUpcomingFollowUps(today, dueDate).size());
        
        return stats;
    }

    @Override
    public List<DiseaseType> getDiseaseTypes(String category) {
        if (category != null && !category.isEmpty()) {
            return diseaseTypeRepository.findByCategoryAndStatusOrderBySortOrderAsc(category, 1);
        }
        return diseaseTypeRepository.findByStatusOrderBySortOrderAsc(1);
    }

    @Override
    public List<String> getCategories() {
        return diseaseTypeRepository.findAllCategories();
    }
}

