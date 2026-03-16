package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.entity.ChronicDiseaseRecord;
import com.health.usercenter.management.entity.FollowUpRecord;
import com.health.usercenter.management.entity.Patient;
import com.health.usercenter.management.repository.ChronicDiseaseRecordRepository;
import com.health.usercenter.management.repository.FollowUpRecordRepository;
import com.health.usercenter.management.repository.PatientRepository;
import com.health.usercenter.management.service.FollowUpService;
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
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 随访管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FollowUpServiceImpl implements FollowUpService {

    private final FollowUpRecordRepository followUpRecordRepository;
    private final ChronicDiseaseRecordRepository chronicRecordRepository;
    private final PatientRepository patientRepository;

    @Override
    @Transactional
    public FollowUpRecord create(FollowUpRecord record) {
        // 验证慢病档案存在
        Long chronicRecordId = record.getChronicRecordId();
        ChronicDiseaseRecord chronic = chronicRecordRepository.findById(chronicRecordId)
            .orElseThrow(() -> new RuntimeException("慢病档案不存在: " + chronicRecordId));
        
        record.setPatientId(chronic.getPatientId());
        if (record.getFollowUpDate() == null) {
            record.setFollowUpDate(LocalDateTime.now());
        }
        
        record = followUpRecordRepository.save(record);
        
        // 更新下次随访日期
        if (chronic.getFollowUpFrequency() != null) {
            chronic.setNextFollowUp(LocalDate.now().plusDays(chronic.getFollowUpFrequency()));
            chronicRecordRepository.save(chronic);
        }
        
        log.info("创建随访记录成功: id={}, chronicRecordId={}", record.getId(), record.getChronicRecordId());
        return record;
    }

    @Override
    public FollowUpRecord getById(Long id) {
        return followUpRecordRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("随访记录不存在: " + id));
    }

    @Override
    @Transactional
    public FollowUpRecord update(Long id, FollowUpRecord updates) {
        FollowUpRecord record = getById(id);
        
        if (updates.getFollowUpType() != null) record.setFollowUpType(updates.getFollowUpType());
        if (updates.getFollowUpDate() != null) record.setFollowUpDate(updates.getFollowUpDate());
        if (updates.getSymptoms() != null) record.setSymptoms(updates.getSymptoms());
        if (updates.getVitalSigns() != null) record.setVitalSigns(updates.getVitalSigns());
        if (updates.getMedicationCompliance() != null) record.setMedicationCompliance(updates.getMedicationCompliance());
        if (updates.getLifestyle() != null) record.setLifestyle(updates.getLifestyle());
        if (updates.getLabResults() != null) record.setLabResults(updates.getLabResults());
        if (updates.getConditionAssessment() != null) record.setConditionAssessment(updates.getConditionAssessment());
        if (updates.getIntervention() != null) record.setIntervention(updates.getIntervention());
        if (updates.getNextPlan() != null) record.setNextPlan(updates.getNextPlan());
        
        record = followUpRecordRepository.save(record);
        log.info("更新随访记录成功: id={}", id);
        return record;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        FollowUpRecord record = getById(id);
        followUpRecordRepository.delete(record);
        log.info("删除随访记录成功: id={}", id);
    }

    @Override
    public Page<FollowUpRecord> search(int page, int size, Long patientId, Long chronicRecordId,
                                         String followUpType, String conditionAssessment,
                                         LocalDate startDate, LocalDate endDate) {
        int adjustedPage = Math.max(page - 1, 0);
        Pageable pageable = PageRequest.of(adjustedPage, size, Sort.by(Sort.Direction.DESC, "followUpDate"));

        Specification<FollowUpRecord> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (patientId != null) {
                predicates.add(cb.equal(root.get("patientId"), patientId));
            }
            if (chronicRecordId != null) {
                predicates.add(cb.equal(root.get("chronicRecordId"), chronicRecordId));
            }
            if (followUpType != null && !followUpType.isEmpty()) {
                predicates.add(cb.equal(root.get("followUpType"), followUpType));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("followUpDate"), startDate.atStartOfDay()));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("followUpDate"), endDate.atTime(LocalTime.MAX)));
            }
            if (conditionAssessment != null && !conditionAssessment.isEmpty()) {
                predicates.add(cb.equal(root.get("conditionAssessment"), conditionAssessment));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<FollowUpRecord> result = followUpRecordRepository.findAll(spec, pageable);

        // 填充患者和疾病信息
        fillFollowUpInfo(result.getContent());

        return result;
    }

    /**
     * 填充随访记录的患者和疾病信息
     */
    private void fillFollowUpInfo(List<FollowUpRecord> records) {
        if (records == null || records.isEmpty()) {
            return;
        }

        // 收集需要查询的患者ID和慢病记录ID
        Set<Long> patientIds = new HashSet<>();
        Set<Long> chronicRecordIds = new HashSet<>();

        for (FollowUpRecord record : records) {
            if (record.getPatientId() != null) {
                patientIds.add(record.getPatientId());
            }
            if (record.getChronicRecordId() != null) {
                chronicRecordIds.add(record.getChronicRecordId());
            }
        }

        // 批量查询患者信息
        Map<Long, Patient> patientMap = new HashMap<>();
        if (!patientIds.isEmpty()) {
            List<Patient> patients = patientRepository.findAllById(patientIds);
            patientMap = patients.stream()
                .collect(Collectors.toMap(Patient::getId, java.util.function.Function.identity()));
        }

        // 批量查询慢病记录信息
        Map<Long, ChronicDiseaseRecord> chronicMap = new HashMap<>();
        if (!chronicRecordIds.isEmpty()) {
            List<ChronicDiseaseRecord> chronicRecords = chronicRecordRepository.findAllById(chronicRecordIds);
            chronicMap = chronicRecords.stream()
                .collect(Collectors.toMap(ChronicDiseaseRecord::getId, java.util.function.Function.identity()));
        }

        // 填充信息
        for (FollowUpRecord record : records) {
            // 填充患者信息
            if (record.getPatientId() != null) {
                Patient patient = patientMap.get(record.getPatientId());
                if (patient != null) {
                    record.setPatientName(patient.getName());
                    record.setPatientNo(patient.getPatientNo());
                }
            }

            // 填充疾病信息
            if (record.getChronicRecordId() != null) {
                ChronicDiseaseRecord chronic = chronicMap.get(record.getChronicRecordId());
                if (chronic != null) {
                    record.setDiseaseName(chronic.getDiseaseName());
                }
            }
        }
    }

    @Override
    public List<FollowUpRecord> getByPatientId(Long patientId) {
        return followUpRecordRepository.findByPatientIdOrderByFollowUpDateDesc(patientId);
    }

    @Override
    public List<FollowUpRecord> getByChronicRecordId(Long chronicRecordId) {
        return followUpRecordRepository.findByChronicRecordIdOrderByFollowUpDateDesc(chronicRecordId);
    }

    @Override
    public List<ChronicDiseaseRecord> getPendingFollowUps(int days) {
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(days);
        return chronicRecordRepository.findUpcomingFollowUps(start, end);
    }

    @Override
    public List<ChronicDiseaseRecord> getOverdueFollowUps() {
        LocalDate today = LocalDate.now();
        return chronicRecordRepository.findUpcomingFollowUps(today.minusDays(30), today.minusDays(1));
    }

    @Override
    @Transactional
    public FollowUpRecord complete(Long id, FollowUpRecord data) {
        FollowUpRecord record = getById(id);
        
        if (data.getSymptoms() != null) record.setSymptoms(data.getSymptoms());
        if (data.getVitalSigns() != null) record.setVitalSigns(data.getVitalSigns());
        if (data.getConditionAssessment() != null) record.setConditionAssessment(data.getConditionAssessment());
        if (data.getIntervention() != null) record.setIntervention(data.getIntervention());
        if (data.getNextPlan() != null) record.setNextPlan(data.getNextPlan());
        
        record = followUpRecordRepository.save(record);
        log.info("完成随访记录成功: id={}", id);
        return record;
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        long total = followUpRecordRepository.count();
        stats.put("total", total);
        stats.put("completionRate", 100.0);
        stats.put("completed", total);
        
        return stats;
    }
}

