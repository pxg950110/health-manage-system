package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.CreateSpecialDiseaseRequest;
import com.health.usercenter.management.dto.UpdateSpecialDiseaseRequest;
import com.health.usercenter.management.entity.Patient;
import com.health.usercenter.management.entity.SpecialDiseaseRecord;
import com.health.usercenter.management.entity.SpecialDiseaseType;
import com.health.usercenter.management.repository.PatientRepository;
import com.health.usercenter.management.repository.SpecialDiseaseRecordRepository;
import com.health.usercenter.management.repository.SpecialDiseaseTypeRepository;
import com.health.usercenter.management.service.SpecialDiseaseService;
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
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 专病档案服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SpecialDiseaseServiceImpl implements SpecialDiseaseService {

    private final SpecialDiseaseRecordRepository specialDiseaseRecordRepository;
    private final SpecialDiseaseTypeRepository specialDiseaseTypeRepository;
    private final PatientRepository patientRepository;

    @Override
    @Transactional
    public SpecialDiseaseRecord create(CreateSpecialDiseaseRequest request) {
        // 获取专病类型信息
        SpecialDiseaseType diseaseType = specialDiseaseTypeRepository.findById(request.getDiseaseTypeId())
            .orElseThrow(() -> new RuntimeException("专病类型不存在: " + request.getDiseaseTypeId()));

        // 获取患者信息
        Patient patient = patientRepository.findById(request.getPatientId())
            .orElseThrow(() -> new RuntimeException("患者不存在: " + request.getPatientId()));

        SpecialDiseaseRecord record = new SpecialDiseaseRecord();
        record.setPatientId(request.getPatientId());
        record.setPatientName(patient.getName());
        record.setPatientNo(patient.getPatientNo());
        record.setDiseaseTypeId(request.getDiseaseTypeId());
        record.setDiseaseCode(diseaseType.getDiseaseCode());
        record.setDiseaseName(diseaseType.getDiseaseName());
        record.setDiagnosisDate(request.getDiagnosisDate());
        record.setDiagnosisHospital(request.getDiagnosisHospital());
        record.setDiagnosisDoctor(request.getDiagnosisDoctor());
        record.setIcdCode(request.getIcdCode());
        record.setSeverity(request.getSeverity());
        record.setRiskLevel(request.getRiskLevel());
        record.setStage(request.getStage());
        record.setComplications(request.getComplications());
        record.setManagementPlan(request.getManagementPlan());
        record.setTargetValues(request.getTargetValues());
        record.setFollowUpFrequency(request.getFollowUpFrequency() != null ? request.getFollowUpFrequency() : 30);
        record.setNextFollowUp(request.getNextFollowUp());

        record = specialDiseaseRecordRepository.save(record);
        log.info("创建专病档案成功: id={}, patientId={}, diseaseType={}", record.getId(), record.getPatientId(), record.getDiseaseName());
        return record;
    }

    @Override
    public SpecialDiseaseRecord getById(Long id) {
        SpecialDiseaseRecord record = specialDiseaseRecordRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("专病档案不存在: " + id));
        fillPatientInfo(Collections.singletonList(record));
        return record;
    }

    @Override
    @Transactional
    public SpecialDiseaseRecord update(Long id, UpdateSpecialDiseaseRequest request) {
        SpecialDiseaseRecord record = getById(id);

        if (request.getDiagnosisDate() != null) record.setDiagnosisDate(request.getDiagnosisDate());
        if (request.getDiagnosisHospital() != null) record.setDiagnosisHospital(request.getDiagnosisHospital());
        if (request.getDiagnosisDoctor() != null) record.setDiagnosisDoctor(request.getDiagnosisDoctor());
        if (request.getIcdCode() != null) record.setIcdCode(request.getIcdCode());
        if (request.getSeverity() != null) record.setSeverity(request.getSeverity());
        if (request.getRiskLevel() != null) record.setRiskLevel(request.getRiskLevel());
        if (request.getStage() != null) record.setStage(request.getStage());
        if (request.getComplications() != null) record.setComplications(request.getComplications());
        if (request.getManagementPlan() != null) record.setManagementPlan(request.getManagementPlan());
        if (request.getTargetValues() != null) record.setTargetValues(request.getTargetValues());
        if (request.getFollowUpFrequency() != null) record.setFollowUpFrequency(request.getFollowUpFrequency());
        if (request.getNextFollowUp() != null) record.setNextFollowUp(request.getNextFollowUp());

        record = specialDiseaseRecordRepository.save(record);
        log.info("更新专病档案成功: id={}", id);
        return record;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SpecialDiseaseRecord record = getById(id);
        specialDiseaseRecordRepository.delete(record);
        log.info("删除专病档案成功: id={}", id);
    }

    @Override
    public List<SpecialDiseaseRecord> getByPatientId(Long patientId) {
        List<SpecialDiseaseRecord> records = specialDiseaseRecordRepository.findByPatientId(patientId);
        fillPatientInfo(records);
        return records;
    }

    @Override
    public Page<SpecialDiseaseRecord> search(int page, int size, Long patientId, String patientName,
                                              Long diseaseTypeId, String diseaseName, String status,
                                              String severity, String riskLevel, Boolean hasFollowUpDue,
                                              String diseaseCode) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<SpecialDiseaseRecord> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (patientId != null) {
                predicates.add(cb.equal(root.get("patientId"), patientId));
            }
            if (patientName != null && !patientName.trim().isEmpty()) {
                predicates.add(cb.like(root.get("patientName"), "%" + patientName.trim() + "%"));
            }
            if (diseaseTypeId != null) {
                predicates.add(cb.equal(root.get("diseaseTypeId"), diseaseTypeId));
            }
            if (diseaseName != null && !diseaseName.trim().isEmpty()) {
                predicates.add(cb.like(root.get("diseaseName"), "%" + diseaseName.trim() + "%"));
            }
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (severity != null && !severity.isEmpty()) {
                predicates.add(cb.equal(root.get("severity"), severity));
            }
            if (riskLevel != null && !riskLevel.isEmpty()) {
                predicates.add(cb.equal(root.get("riskLevel"), riskLevel));
            }
            if (diseaseCode != null && !diseaseCode.trim().isEmpty()) {
                predicates.add(cb.equal(root.get("diseaseCode"), diseaseCode.trim()));
            }
            if (Boolean.TRUE.equals(hasFollowUpDue)) {
                LocalDate today = LocalDate.now();
                LocalDate dueDate = today.plusDays(7);
                predicates.add(cb.isNotNull(root.get("nextFollowUp")));
                predicates.add(cb.lessThanOrEqualTo(root.get("nextFollowUp"), dueDate));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<SpecialDiseaseRecord> result = specialDiseaseRecordRepository.findAll(spec, pageable);
        fillPatientInfo(result.getContent());
        return result;
    }

    @Override
    @Transactional
    public void updateStatus(Long id, String status) {
        SpecialDiseaseRecord record = getById(id);
        record.setStatus(status);
        specialDiseaseRecordRepository.save(record);
        log.info("更新专病档案状态成功: id={}, status={}", id, status);
    }

    @Override
    @Transactional
    public void updateFollowUpPlan(Long id, LocalDate nextFollowUp, Integer followUpFrequency) {
        SpecialDiseaseRecord record = getById(id);
        if (nextFollowUp != null) {
            record.setNextFollowUp(nextFollowUp);
        }
        if (followUpFrequency != null) {
            record.setFollowUpFrequency(followUpFrequency);
        }
        specialDiseaseRecordRepository.save(record);
        log.info("更新随访计划成功: id={}", id);
    }

    @Override
    public List<SpecialDiseaseRecord> getPendingFollowUps(int days) {
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(days);
        List<SpecialDiseaseRecord> records = specialDiseaseRecordRepository.findUpcomingFollowUps(start, end);
        fillPatientInfo(records);
        return records;
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("total", specialDiseaseRecordRepository.count());
        stats.put("active", specialDiseaseRecordRepository.countByStatus("active"));
        stats.put("stable", specialDiseaseRecordRepository.countByStatus("stable"));
        stats.put("controlled", specialDiseaseRecordRepository.countByStatus("controlled"));
        stats.put("worsening", specialDiseaseRecordRepository.countByStatus("worsening"));
        stats.put("closed", specialDiseaseRecordRepository.countByStatus("closed"));
        stats.put("activePatients", specialDiseaseRecordRepository.countDistinctActivePatients());

        // 风险等级统计
        Map<String, Long> riskLevelStats = new HashMap<>();
        List<Object[]> riskLevelCounts = specialDiseaseRecordRepository.countByRiskLevel();
        for (Object[] row : riskLevelCounts) {
            String level = (String) row[0];
            Long count = (Long) row[1];
            if (level != null) {
                riskLevelStats.put(level, count);
            }
        }
        stats.put("riskLevels", riskLevelStats);

        // 严重程度统计
        Map<String, Long> severityStats = new HashMap<>();
        List<Object[]> severityCounts = specialDiseaseRecordRepository.countBySeverity();
        for (Object[] row : severityCounts) {
            String severity = (String) row[0];
            Long count = (Long) row[1];
            if (severity != null) {
                severityStats.put(severity, count);
            }
        }
        stats.put("severity", severityStats);

        // 待随访数量
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(7);
        stats.put("pendingFollowUp", (long) specialDiseaseRecordRepository.findUpcomingFollowUps(today, dueDate).size());

        return stats;
    }

    @Override
    public List<Map<String, Object>> getDiseaseTypeStatistics() {
        List<Map<String, Object>> result = new ArrayList<>();
        List<Object[]> diseaseTypeCounts = specialDiseaseRecordRepository.countByDiseaseType();

        for (Object[] row : diseaseTypeCounts) {
            Map<String, Object> item = new HashMap<>();
            item.put("diseaseTypeId", row[0]);
            item.put("diseaseName", row[1]);
            item.put("count", row[2]);
            result.add(item);
        }

        return result;
    }

    /**
     * 填充患者信息
     */
    private void fillPatientInfo(List<SpecialDiseaseRecord> records) {
        if (records == null || records.isEmpty()) {
            return;
        }

        Set<Long> patientIds = records.stream()
            .map(SpecialDiseaseRecord::getPatientId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        if (patientIds.isEmpty()) {
            return;
        }

        List<Patient> patients = patientRepository.findAllById(patientIds);
        Map<Long, Patient> patientMap = patients.stream()
            .collect(Collectors.toMap(Patient::getId, Function.identity()));

        for (SpecialDiseaseRecord record : records) {
            if (record.getPatientId() != null) {
                Patient patient = patientMap.get(record.getPatientId());
                if (patient != null) {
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
}
