package com.health.usercenter.management.service.merge.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.usercenter.management.dto.merge.*;
import com.health.usercenter.management.entity.Patient;
import com.health.usercenter.management.entity.PatientMergeLog;
import com.health.usercenter.management.repository.PatientMergeLogRepository;
import com.health.usercenter.management.repository.PatientRepository;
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

    @Override
    public List<DuplicateGroupDTO> detectDuplicates(DuplicateCheckRequest request) {
        List<Patient> patients;
        if (request.getPatientIds() != null && !request.getPatientIds().isEmpty()) {
            patients = patientRepository.findAllById(request.getPatientIds());
        } else {
            patients = patientRepository.findByStatus(Patient.PatientStatus.ACTIVE);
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
            merged.setStatus(Patient.PatientStatus.MERGED);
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
            patient.setStatus(Patient.PatientStatus.ACTIVE);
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
                .gender(patient.getGender() != null ? patient.getGender().name() : null)
                .birthDate(patient.getBirthDate() != null ? patient.getBirthDate().toString() : null)
                .phone(patient.getPhone())
                .idCard(patient.getIdCard())
                .status(patient.getStatus() != null ? patient.getStatus().name() : null)
                .riskLevel(patient.getRiskLevel() != null ? patient.getRiskLevel().name() : null)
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
        // TODO: 查询该患者的所有关联记录
        return new ArrayList<>();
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
        // TODO: 迁移就诊记录、随访记录、健康档案等关联数据
        log.info("迁移关联数据: from={} to={}", mergedId, masterId);
    }

    private void restoreRelatedData(Long patientId, Long masterId) {
        // TODO: 恢复关联数据指向
        log.info("恢复关联数据: patientId={} from masterId={}", patientId, masterId);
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
                .gender(patient.getGender() != null ? patient.getGender().name() : null)
                .birthDate(patient.getBirthDate() != null ? patient.getBirthDate().toString() : null)
                .phone(patient.getPhone())
                .idCard(patient.getIdCard())
                .address(patient.getAddress())
                .emergencyContact(patient.getEmergencyContact())
                .emergencyPhone(patient.getEmergencyPhone())
                .riskLevel(patient.getRiskLevel() != null ? patient.getRiskLevel().name() : null)
                .status(patient.getStatus() != null ? patient.getStatus().name() : null)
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
