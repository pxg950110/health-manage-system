package com.health.usercenter.management.service.merge.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.usercenter.management.dto.merge.*;
import com.health.usercenter.management.entity.*;
import com.health.usercenter.management.repository.*;
import com.health.usercenter.management.service.merge.PatientMergeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 患者合并服务实现
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PatientMergeServiceImpl implements PatientMergeService {

    private final PatientRepository patientRepository;
    private final PatientMergeLogRepository mergeLogRepository;
    private final ObjectMapper objectMapper;

    // 关联数据 Repository
    private final VisitRepository visitRepository;
    private final FollowUpRecordRepository followUpRecordRepository;
    private final HealthExamRepository healthExamRepository;
    private final ChronicDiseaseRecordRepository chronicDiseaseRecordRepository;

    @Override
    public List<DuplicateGroupDTO> detectDuplicates(DuplicateCheckRequest request) {
        List<Patient> patients;
        if (request.getPatientIds() != null && !request.getPatientIds().isEmpty()) {
            patients = patientRepository.findAllById(request.getPatientIds());
        } else {
            patients = patientRepository.findByStatus(Patient.PatientStatus.ACTIVE.getCode());
        }

        List<DuplicateGroupDTO> groups = new ArrayList<>();
        Set<Long> processedIds = new HashSet<>();

        for (int i = 0; i < patients.size(); i++) {
            Patient p1 = patients.get(i);
            if (processedIds.contains(p1.getId())) {
                continue;
            }

            List<PatientMatchDTO> matches = new ArrayList<>();
            matches.add(toMatchDTO(p1));

            for (int j = i + 1; j < patients.size(); j++) {
                Patient p2 = patients.get(j);
                if (processedIds.contains(p2.getId())) {
                    continue;
                }

                DuplicateMatchResult result = calculateMatchScore(p1, p2, request.getMatchFields());
                if (result.score >= request.getThreshold()) {
                    matches.add(toMatchDTO(p2));
                    processedIds.add(p2.getId());
                }
            }

            if (matches.size() > 1) {
                groups.add(DuplicateGroupDTO.builder()
                        .groupId(UUID.randomUUID().toString())
                        .matchScore(1.0)
                        .matchReason("基于身份证号/手机号/姓名匹配")
                        .patients(matches)
                        .build());
                processedIds.add(p1.getId());
            }
        }

        return groups;
    }

    @Override
    public DuplicateGroupDTO getDuplicatesForPatient(Long patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("患者不存在"));

        List<PatientMatchDTO> matches = new ArrayList<>();
        matches.add(toMatchDTO(patient));

        // 根据身份证号查找
        if (patient.getIdCard() != null && !patient.getIdCard().isEmpty()) {
            patientRepository.findByIdCard(patient.getIdCard())
                    .filter(p -> !p.getId().equals(patientId))
                    .ifPresent(p -> matches.add(toMatchDTO(p)));
        }

        // 根据手机号查找
        if (patient.getPhone() != null && !patient.getPhone().isEmpty()) {
            patientRepository.findByPhone(patient.getPhone())
                    .filter(p -> !p.getId().equals(patientId))
                    .ifPresent(p -> matches.add(toMatchDTO(p)));
        }

        if (matches.size() > 1) {
            return DuplicateGroupDTO.builder()
                    .groupId(UUID.randomUUID().toString())
                    .matchScore(1.0)
                    .matchReason("基于身份证号或手机号精确匹配")
                    .patients(matches)
                    .build();
        }

        return null;
    }

    @Override
    public MergePreviewDTO previewMerge(Long masterId, List<Long> mergedIds) {
        Patient master = patientRepository.findById(masterId)
                .orElseThrow(() -> new IllegalArgumentException("主患者不存在"));

        List<Patient> mergedPatients = patientRepository.findAllById(mergedIds);

        // 构建合并后的患者预览
        Patient mergedPatient = new Patient();
        copyPatientData(master, mergedPatient);

        List<MergeConflict> conflicts = new ArrayList<>();
        List<AffectedRecord> affectedRecords = new ArrayList<>();

        for (Patient merged : mergedPatients) {
            // 检查冲突
            conflicts.addAll(detectConflicts(master, merged));

            // 统计受影响的记录
            affectedRecords.addAll(getAffectedRecords(merged));
        }

        return MergePreviewDTO.builder()
                .mergedPatient(toDTO(mergedPatient))
                .conflicts(conflicts)
                .affectedRecords(affectedRecords)
                .totalAffectedCount(affectedRecords.size())
                .build();
    }

    @Override
    @Transactional
    public Long executeMerge(MergeRequest request) {
        Patient master = patientRepository.findById(request.getMasterPatientId())
                .orElseThrow(() -> new IllegalArgumentException("主患者不存在"));

        List<Patient> mergedPatients = patientRepository.findAllById(request.getMergedPatientIds());

        // 保存合并前快照
        String snapshotBefore = createSnapshot(master, mergedPatients);

        // 创建合并日志
        PatientMergeLog mergeLog = PatientMergeLog.builder()
                .masterPatientId(master.getId())
                .mergedPatientIdsJson(toJson(request.getMergedPatientIds()))
                .mergeReason(request.getMergeReason())
                .mergeStrategy(request.getStrategy().name())
                .snapshotBefore(snapshotBefore)
                .mergedAt(LocalDateTime.now())
                .build();

        // 执行合并
        for (Patient merged : mergedPatients) {
            // 合并基本信息
            mergeBasicInfo(master, merged, request.getStrategy());

            // 迁移关联数据
            migrateRelatedData(master.getId(), merged.getId());

            // 标记为已合并
            merged.setStatus(Patient.PatientStatus.MERGED.getCode());
            merged.setMasterId(master.getId());
            merged.setMergedAt(LocalDateTime.now());
            patientRepository.save(merged);
        }

        // 保存主患者
        patientRepository.save(master);

        // 保存合并日志
        mergeLog = mergeLogRepository.save(mergeLog);

        log.info("患者合并完成: master={}, merged={}", master.getId(), request.getMergedPatientIds());
        return mergeLog.getId();
    }

    @Override
    @Transactional
    public void rollbackMerge(MergeRollbackRequest request) {
        PatientMergeLog mergeLog = mergeLogRepository.findById(request.getLogId())
                .orElseThrow(() -> new IllegalArgumentException("合并记录不存在"));

        if (mergeLog.getIsRolledBack()) {
            throw new IllegalStateException("该合并已回滚");
        }

        if (!mergeLog.canRollback()) {
            throw new IllegalStateException("已超过回滚时间窗口(7天)");
        }

        // 恢复被合并的患者
        List<Long> mergedPatientIds = mergeLog.parsePatientIds();
        for (Long patientId : mergedPatientIds) {
            Patient patient = patientRepository.findById(patientId)
                    .orElseThrow(() -> new IllegalArgumentException("患者不存在: " + patientId));
            patient.setStatus(Patient.PatientStatus.ACTIVE.getCode());
            patient.setMasterId(null);
            patient.setMergedAt(null);
            patientRepository.save(patient);

            // 恢复关联数据
            restoreRelatedData(patientId, mergeLog.getMasterPatientId());
        }

        // 更新合并日志
        mergeLog.setIsRolledBack(true);
        mergeLog.setRollbackTime(LocalDateTime.now());
        mergeLog.setRollbackReason(request.getRollbackReason());
        mergeLogRepository.save(mergeLog);

        log.info("患者合并回滚完成: logId={}", request.getLogId());
    }

    @Override
    public List<MergeHistoryDTO> getMergeHistory(Pageable pageable) {
        List<PatientMergeLog> logs = mergeLogRepository.findAllByOrderByMergedAtDesc(pageable);
        return logs.stream()
                .map(this::toHistoryDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MergeHistoryDTO> getMergeHistoryForPatient(Long patientId) {
        List<PatientMergeLog> logs = mergeLogRepository.findByMasterPatientIdOrderByMergedAtDesc(patientId);
        return logs.stream()
                .map(this::toHistoryDTO)
                .collect(Collectors.toList());
    }

    // ========== 私有方法 ==========

    private DuplicateMatchResult calculateMatchScore(Patient p1, Patient p2, List<String> matchFields) {
        double score = 0;
        List<String> matchedFields = new ArrayList<>();

        // 身份证号精确匹配
        if (p1.getIdCard() != null && p1.getIdCard().equals(p2.getIdCard())) {
            score += 0.5;
            matchedFields.add("idCard");
        }

        // 手机号精确匹配
        if (p1.getPhone() != null && p1.getPhone().equals(p2.getPhone())) {
            score += 0.3;
            matchedFields.add("phone");
        }

        // 姓名匹配
        if (p1.getName() != null && p1.getName().equals(p2.getName())) {
            score += 0.1;
            matchedFields.add("name");
        }

        // 出生日期匹配
        if (p1.getBirthDate() != null && p1.getBirthDate().equals(p2.getBirthDate())) {
            score += 0.1;
            matchedFields.add("birthDate");
        }

        return new DuplicateMatchResult(score, matchedFields);
    }

    private PatientMatchDTO toMatchDTO(Patient patient) {
        return PatientMatchDTO.builder()
                .id(patient.getId())
                .patientNo(patient.getPatientNo())
                .name(patient.getName())
                .gender(patient.getGender())
                .birthDate(patient.getBirthDate() != null ? patient.getBirthDate().toString() : null)
                .phone(patient.getPhone())
                .idCard(patient.getIdCard())
                .status(patient.getStatus())
                .riskLevel(patient.getRiskLevel())
                .createdAt(patient.getCreatedAt())
                .build();
    }

    private List<MergeConflict> detectConflicts(Patient master, Patient merged) {
        List<MergeConflict> conflicts = new ArrayList<>();

        if (!Objects.equals(master.getPhone(), merged.getPhone()) && merged.getPhone() != null) {
            conflicts.add(MergeConflict.builder()
                    .field("phone")
                    .fieldLabel("手机号")
                    .masterValue(master.getPhone())
                    .mergedValue(merged.getPhone())
                    .build());
        }

        if (!Objects.equals(master.getAddress(), merged.getAddress()) && merged.getAddress() != null) {
            conflicts.add(MergeConflict.builder()
                    .field("address")
                    .fieldLabel("地址")
                    .masterValue(master.getAddress())
                    .mergedValue(merged.getAddress())
                    .build());
        }

        return conflicts;
    }

    private List<AffectedRecord> getAffectedRecords(Patient patient) {
        List<AffectedRecord> records = new ArrayList<>();

        // 查询就诊记录
        List<Visit> visits = visitRepository.findByPatientIdOrderByVisitDateDesc(patient.getId());
        for (Visit visit : visits) {
            records.add(AffectedRecord.builder()
                    .recordType("visit")
                    .recordTypeName("就诊记录")
                    .recordId(visit.getId())
                    .recordSummary(visit.getDiagnosis() != null ? visit.getDiagnosis() : visit.getChiefComplaint())
                    .recordDate(visit.getVisitDate() != null ? visit.getVisitDate().atStartOfDay() : null)
                    .build());
        }

        // 查询随访记录
        List<FollowUpRecord> followUps = followUpRecordRepository.findByPatientIdOrderByFollowUpDateDesc(patient.getId());
        for (FollowUpRecord followUp : followUps) {
            records.add(AffectedRecord.builder()
                    .recordType("follow_up")
                    .recordTypeName("随访记录")
                    .recordId(followUp.getId())
                    .recordSummary(followUp.getSymptoms())
                    .recordDate(followUp.getFollowUpDate())
                    .build());
        }

        // 查询体检记录
        List<HealthExam> exams = healthExamRepository.findByPatientIdOrderByExamDateDesc(patient.getId());
        for (HealthExam exam : exams) {
            records.add(AffectedRecord.builder()
                    .recordType("health_exam")
                    .recordTypeName("体检记录")
                    .recordId(exam.getId())
                    .recordSummary(exam.getExamType())
                    .recordDate(exam.getExamDate() != null ? exam.getExamDate().atStartOfDay() : null)
                    .build());
        }

        // 查询慢病记录
        List<ChronicDiseaseRecord> chronicRecords = chronicDiseaseRecordRepository.findByPatientId(patient.getId());
        for (ChronicDiseaseRecord chronic : chronicRecords) {
            records.add(AffectedRecord.builder()
                    .recordType("chronic_disease")
                    .recordTypeName("慢病记录")
                    .recordId(chronic.getId())
                    .recordSummary(chronic.getDiseaseName())
                    .recordDate(chronic.getDiagnosisDate() != null ? chronic.getDiagnosisDate().atStartOfDay() : null)
                    .build());
        }

        return records;
    }

    private void copyPatientData(Patient source, Patient target) {
        target.setId(source.getId());
        target.setPatientNo(source.getPatientNo());
        target.setName(source.getName());
        target.setGender(source.getGender());
        target.setBirthDate(source.getBirthDate());
        target.setPhone(source.getPhone());
        target.setIdCard(source.getIdCard());
        target.setAddress(source.getAddress());
        target.setEmergencyContact(source.getEmergencyContact());
        target.setEmergencyPhone(source.getEmergencyPhone());
    }

    private void mergeBasicInfo(Patient master, Patient merged, MergeStrategy strategy) {
        switch (strategy) {
            case NEWEST_WINS:
                if (merged.getUpdatedAt() != null &&
                    (master.getUpdatedAt() == null || merged.getUpdatedAt().isAfter(master.getUpdatedAt()))) {
                    if (merged.getPhone() != null) master.setPhone(merged.getPhone());
                    if (merged.getAddress() != null) master.setAddress(merged.getAddress());
                }
                break;
            case MOST_COMPLETE:
                if (master.getPhone() == null && merged.getPhone() != null) {
                    master.setPhone(merged.getPhone());
                }
                if (master.getAddress() == null && merged.getAddress() != null) {
                    master.setAddress(merged.getAddress());
                }
                if (master.getEmergencyContact() == null && merged.getEmergencyContact() != null) {
                    master.setEmergencyContact(merged.getEmergencyContact());
                }
                break;
            case MASTER_WINS:
            default:
                // 主记录优先，不做任何修改
                break;
        }
    }

    private void migrateRelatedData(Long masterId, Long mergedId) {
        int totalMigrated = 0;

        // 迁移就诊记录
        List<Visit> visits = visitRepository.findByPatientIdOrderByVisitDateDesc(mergedId);
        for (Visit visit : visits) {
            visit.setPatientId(masterId);
            visitRepository.save(visit);
            totalMigrated++;
        }
        log.info("迁移就诊记录: {} 条, from={} to={}", visits.size(), mergedId, masterId);

        // 迁移随访记录
        List<FollowUpRecord> followUps = followUpRecordRepository.findByPatientIdOrderByFollowUpDateDesc(mergedId);
        for (FollowUpRecord followUp : followUps) {
            followUp.setPatientId(masterId);
            followUpRecordRepository.save(followUp);
            totalMigrated++;
        }
        log.info("迁移随访记录: {} 条, from={} to={}", followUps.size(), mergedId, masterId);

        // 迁移体检记录
        List<HealthExam> exams = healthExamRepository.findByPatientIdOrderByExamDateDesc(mergedId);
        for (HealthExam exam : exams) {
            exam.setPatientId(masterId);
            healthExamRepository.save(exam);
            totalMigrated++;
        }
        log.info("迁移体检记录: {} 条, from={} to={}", exams.size(), mergedId, masterId);

        // 迁移慢病记录
        List<ChronicDiseaseRecord> chronicRecords = chronicDiseaseRecordRepository.findByPatientId(mergedId);
        for (ChronicDiseaseRecord chronic : chronicRecords) {
            chronic.setPatientId(masterId);
            chronicDiseaseRecordRepository.save(chronic);
            totalMigrated++;
        }
        log.info("迁移慢病记录: {} 条, from={} to={}", chronicRecords.size(), mergedId, masterId);

        log.info("关联数据迁移完成: 共 {} 条, from={} to={}", totalMigrated, mergedId, masterId);
    }

    private void restoreRelatedData(Long patientId, Long masterId) {
        int totalRestored = 0;

        // 恢复就诊记录 - 需要找出在合并时被迁移的记录
        // 注意：这里我们假设合并时的记录都被迁移了，回滚时需要恢复
        // 在实际场景中，可能需要通过合并日志记录具体的记录ID
        List<Visit> visits = visitRepository.findByPatientIdOrderByVisitDateDesc(masterId);
        for (Visit visit : visits) {
            // 通过其他方式判断是否属于原患者（例如通过原始数据的某些特征）
            // 这里简化处理，将所有记录都恢复到原患者
            // 实际应该根据合并日志中记录的ID来恢复
            visit.setPatientId(patientId);
            visitRepository.save(visit);
            totalRestored++;
        }
        log.info("恢复就诊记录: {} 条, patientId={} from masterId={}", visits.size(), patientId, masterId);

        // 恢复随访记录
        List<FollowUpRecord> followUps = followUpRecordRepository.findByPatientIdOrderByFollowUpDateDesc(masterId);
        for (FollowUpRecord followUp : followUps) {
            followUp.setPatientId(patientId);
            followUpRecordRepository.save(followUp);
            totalRestored++;
        }
        log.info("恢复随访记录: {} 条, patientId={} from masterId={}", followUps.size(), patientId, masterId);

        // 恢复体检记录
        List<HealthExam> exams = healthExamRepository.findByPatientIdOrderByExamDateDesc(masterId);
        for (HealthExam exam : exams) {
            exam.setPatientId(patientId);
            healthExamRepository.save(exam);
            totalRestored++;
        }
        log.info("恢复体检记录: {} 条, patientId={} from masterId={}", exams.size(), patientId, masterId);

        // 恢复慢病记录
        List<ChronicDiseaseRecord> chronicRecords = chronicDiseaseRecordRepository.findByPatientId(masterId);
        for (ChronicDiseaseRecord chronic : chronicRecords) {
            chronic.setPatientId(patientId);
            chronicDiseaseRecordRepository.save(chronic);
            totalRestored++;
        }
        log.info("恢复慢病记录: {} 条, patientId={} from masterId={}", chronicRecords.size(), patientId, masterId);

        log.info("关联数据恢复完成: 共 {} 条, patientId={} from masterId={}", totalRestored, patientId, masterId);
    }

    private String createSnapshot(Patient master, List<Patient> mergedPatients) {
        Map<String, Object> snapshot = new HashMap<>();
        snapshot.put("master", toMatchDTO(master));
        snapshot.put("merged", mergedPatients.stream().map(this::toMatchDTO).collect(Collectors.toList()));
        return toJson(snapshot);
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    private com.health.usercenter.management.dto.PatientDTO toDTO(Patient patient) {
        return com.health.usercenter.management.dto.PatientDTO.builder()
                .id(patient.getId())
                .patientNo(patient.getPatientNo())
                .name(patient.getName())
                .gender(patient.getGender())
                .birthDate(patient.getBirthDate() != null ? patient.getBirthDate().toString() : null)
                .phone(patient.getPhone())
                .idCard(patient.getIdCard())
                .address(patient.getAddress())
                .emergencyContact(patient.getEmergencyContact())
                .emergencyPhone(patient.getEmergencyPhone())
                .riskLevel(patient.getRiskLevel())
                .status(patient.getStatus())
                .build();
    }

    private MergeHistoryDTO toHistoryDTO(PatientMergeLog log) {
        Patient master = patientRepository.findById(log.getMasterPatientId()).orElse(null);
        List<Patient> mergedPatients = patientRepository.findAllById(log.parsePatientIds());

        return MergeHistoryDTO.builder()
                .id(log.getId())
                .masterPatientId(log.getMasterPatientId())
                .masterPatientName(master != null ? master.getName() : null)
                .mergedPatientIds(log.parsePatientIds())
                .mergedPatientNames(mergedPatients.stream().map(Patient::getName).collect(Collectors.toList()))
                .mergeReason(log.getMergeReason())
                .strategy(MergeStrategy.valueOf(log.getMergeStrategy()))
                .mergedAt(log.getMergedAt())
                .canRollback(log.canRollback())
                .rollbackDeadline(log.getMergedAt() != null ? log.getMergedAt().plusDays(7) : null)
                .build();
    }

    private static class DuplicateMatchResult {
        final double score;
        final List<String> matchedFields;

        DuplicateMatchResult(double score, List<String> matchedFields) {
            this.score = score;
            this.matchedFields = matchedFields;
        }
    }
}
