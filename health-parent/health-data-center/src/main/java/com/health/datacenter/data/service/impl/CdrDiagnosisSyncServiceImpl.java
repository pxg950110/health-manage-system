package com.health.datacenter.data.service.impl;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.config.ChronicDiseaseRuleConfig;
import com.health.datacenter.data.dto.*;
import com.health.datacenter.data.entity.CdrDiagnosis;
import com.health.datacenter.data.entity.CdrHealthProfileLink;
import com.health.datacenter.data.entity.CdrPatientMaster;
import com.health.datacenter.data.entity.PatientDisease;
import com.health.datacenter.data.repository.*;
import com.health.datacenter.data.service.CdrDiagnosisSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * CDR诊断同步服务实现类
 * 提供诊断数据的同步、验证、查询和慢病建档等功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CdrDiagnosisSyncServiceImpl implements CdrDiagnosisSyncService {

    private final CdrDiagnosisRepository cdrDiagnosisRepository;
    private final CdrPatientMasterRepository cdrPatientMasterRepository;
    private final CdrHealthProfileLinkRepository cdrHealthProfileLinkRepository;
    private final PatientDiseaseRepository patientDiseaseRepository;
    private final ChronicDiseaseRuleConfig chronicDiseaseRuleConfig;

    private static final DateTimeFormatter ID_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final int DUPLICATE_CHECK_DAYS = 30; // 重复检查天数

    @Override
    @Transactional
    public DiagnosisSyncResult syncDiagnosis(CdrDiagnosisSyncDTO request) {
        log.info("开始同步诊断记录: patientId={}, diagnosisCode={}, diagnosisName={}",
                request.getPatientId(), request.getDiagnosisCode(), request.getDiagnosisName());

        // 1. 验证患者是否存在
        CdrPatientMaster patient = validatePatientExists(request.getPatientId());

        // 2. 验证ICD编码
        IcdCodeValidateResultDTO validationResult = validateIcdCode(
                request.getDiagnosisCode(), request.getDiagnosisName());

        if (!validationResult.getValid()) {
            throw new BusinessException("ICD编码验证失败: " + validationResult.getErrorMessage());
        }

        // 3. 检查是否重复
        if (isDuplicateDiagnosis(request.getPatientId(), request.getDiagnosisCode(),
                request.getDiagnosisDate())) {
            log.warn("检测到重复诊断: patientId={}, diagnosisCode={}, diagnosisDate={}",
                    request.getPatientId(), request.getDiagnosisCode(), request.getDiagnosisDate());
            // 根据业务需求，可以选择抛出异常或返回现有记录
            // 这里选择返回现有记录
            CdrDiagnosis existingDiagnosis = findExistingDiagnosis(
                    request.getPatientId(), request.getDiagnosisCode(), request.getDiagnosisDate());
            if (existingDiagnosis != null) {
                return new DiagnosisSyncResult(
                        convertToResponseDTO(existingDiagnosis),
                        ChronicDiseaseAutoCreateDTO.notTriggered()
                );
            }
        }

        // 4. 创建诊断记录
        CdrDiagnosis diagnosis = convertToEntity(request);
        CdrDiagnosis savedDiagnosis = cdrDiagnosisRepository.save(diagnosis);

        log.info("诊断记录保存成功: diagnosisId={}, patientId={}",
                savedDiagnosis.getDiagnosisId(), savedDiagnosis.getPatientId());

        // 5. 处理慢病自动建档
        ChronicDiseaseAutoCreateDTO chronicResult = ChronicDiseaseAutoCreateDTO.notTriggered();
        if (Boolean.TRUE.equals(request.getTriggerChronicDiseaseProfile())) {
            chronicResult = handleChronicDiseaseProfiling(savedDiagnosis, patient);
        }

        return new DiagnosisSyncResult(
                convertToResponseDTO(savedDiagnosis),
                chronicResult
        );
    }

    @Override
    @Transactional
    public BatchDiagnosisSyncResult batchSyncDiagnosis(List<CdrDiagnosisSyncDTO> requests) {
        log.info("开始批量同步诊断记录: totalCount={}", requests.size());

        int successCount = 0;
        int failureCount = 0;
        List<DiagnosisSyncResult> results = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        for (CdrDiagnosisSyncDTO request : requests) {
            try {
                DiagnosisSyncResult result = syncDiagnosis(request);
                results.add(result);
                successCount++;
            } catch (Exception e) {
                failureCount++;
                String errorMsg = String.format("同步失败[patientId=%s, diagnosisCode=%s]: %s",
                        request.getPatientId(), request.getDiagnosisCode(), e.getMessage());
                errorMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }

        log.info("批量同步完成: totalCount={}, successCount={}, failureCount={}",
                requests.size(), successCount, failureCount);

        return new BatchDiagnosisSyncResult(requests.size(), successCount, failureCount, results, errorMessages);
    }

    @Override
    public List<CdrDiagnosisResponseDTO> getPatientDiagnosisHistory(String patientId) {
        log.info("查询患者诊断历史: patientId={}", patientId);

        // 验证患者是否存在
        if (!cdrPatientMasterRepository.existsByPatientId(patientId)) {
            throw new BusinessException("患者不存在: " + patientId);
        }

        List<CdrDiagnosis> diagnoses = cdrDiagnosisRepository
                .findByPatientIdOrderByDiagnosisDateDesc(patientId);

        return diagnoses.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CdrDiagnosisResponseDTO getDiagnosisDetail(String diagnosisId) {
        log.info("查询诊断详情: diagnosisId={}", diagnosisId);

        CdrDiagnosis diagnosis = cdrDiagnosisRepository.findByDiagnosisId(diagnosisId)
                .orElseThrow(() -> new BusinessException("诊断记录不存在: " + diagnosisId));

        CdrDiagnosisResponseDTO response = convertToResponseDTO(diagnosis);

        // 补充慢病信息
        List<ChronicDiseaseRuleConfig.ChronicDiseaseMatchResult> chronicMatches =
                identifyChronicDisease(diagnosis.getDiagnosisCode());
        if (!chronicMatches.isEmpty()) {
            response.setIsChronicDisease(true);
            response.setChronicDiseaseType(chronicMatches.get(0).getTypeCode());
        }

        return response;
    }

    @Override
    public List<CdrDiagnosisResponseDTO> getPatientChronicDiseaseDiagnosis(String patientId) {
        log.info("查询患者慢病诊断: patientId={}", patientId);

        // 验证患者是否存在
        if (!cdrPatientMasterRepository.existsByPatientId(patientId)) {
            throw new BusinessException("患者不存在: " + patientId);
        }

        List<CdrDiagnosis> allDiagnoses = cdrDiagnosisRepository
                .findByPatientIdOrderByDiagnosisDateDesc(patientId);

        // 过滤出慢病诊断
        return allDiagnoses.stream()
                .filter(d -> chronicDiseaseRuleConfig.isChronicDisease(d.getDiagnosisCode()))
                .map(d -> {
                    CdrDiagnosisResponseDTO dto = convertToResponseDTO(d);
                    dto.setIsChronicDisease(true);
                    List<ChronicDiseaseRuleConfig.ChronicDiseaseMatchResult> matches =
                            identifyChronicDisease(d.getDiagnosisCode());
                    if (!matches.isEmpty()) {
                        dto.setChronicDiseaseType(matches.get(0).getTypeCode());
                    }
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteDiagnosis(String diagnosisId) {
        log.info("删除诊断记录: diagnosisId={}", diagnosisId);

        CdrDiagnosis diagnosis = cdrDiagnosisRepository.findByDiagnosisId(diagnosisId)
                .orElseThrow(() -> new BusinessException("诊断记录不存在: " + diagnosisId));

        cdrDiagnosisRepository.delete(diagnosis);

        log.info("诊断记录删除成功: diagnosisId={}", diagnosisId);
    }

    @Override
    public IcdCodeValidateResultDTO validateIcdCode(String icdCode, String diagnosisName) {
        log.debug("验证ICD编码: icdCode={}, diagnosisName={}", icdCode, diagnosisName);

        if (icdCode == null || icdCode.isEmpty()) {
            return IcdCodeValidateResultDTO.failure(icdCode, "ICD编码不能为空");
        }

        // 标准化ICD编码
        String normalizedCode = normalizeIcdCode(icdCode);

        // 检查格式
        if (!isValidIcdFormat(normalizedCode)) {
            return IcdCodeValidateResultDTO.failure(icdCode, "ICD编码格式无效");
        }

        // 检查是否为慢病
        List<ChronicDiseaseRuleConfig.ChronicDiseaseMatchResult> chronicMatches =
                identifyChronicDisease(normalizedCode);

        if (!chronicMatches.isEmpty()) {
            ChronicDiseaseRuleConfig.ChronicDiseaseMatchResult firstMatch = chronicMatches.get(0);
            return IcdCodeValidateResultDTO.chronicDisease(
                    normalizedCode,
                    diagnosisName,
                    firstMatch.getTypeCode(),
                    firstMatch.getTypeName()
            );
        }

        return IcdCodeValidateResultDTO.success(normalizedCode, diagnosisName, false);
    }

    @Override
    public List<ChronicDiseaseRuleConfig.ChronicDiseaseMatchResult> identifyChronicDisease(String icdCode) {
        if (icdCode == null || icdCode.isEmpty()) {
            return Collections.emptyList();
        }
        return chronicDiseaseRuleConfig.matchChronicDisease(normalizeIcdCode(icdCode));
    }

    @Override
    public boolean isDuplicateDiagnosis(String patientId, String diagnosisCode, LocalDate diagnosisDate) {
        LocalDate checkDate = diagnosisDate.minusDays(DUPLICATE_CHECK_DAYS);
        List<CdrDiagnosis> existingDiagnoses = cdrDiagnosisRepository
                .findByPatientIdAndDiagnosisDateBetween(patientId, checkDate, diagnosisDate.plusDays(1));

        return existingDiagnoses.stream()
                .anyMatch(d -> d.getDiagnosisCode().equals(diagnosisCode));
    }

    /**
     * 验证患者是否存在
     */
    private CdrPatientMaster validatePatientExists(String patientId) {
        return cdrPatientMasterRepository.findByPatientId(patientId)
                .orElseThrow(() -> new BusinessException("患者不存在: " + patientId));
    }

    /**
     * 查找现有诊断记录
     */
    private CdrDiagnosis findExistingDiagnosis(String patientId, String diagnosisCode, LocalDate diagnosisDate) {
        List<CdrDiagnosis> diagnoses = cdrDiagnosisRepository
                .findByPatientIdAndDiagnosisDateBetween(patientId,
                        diagnosisDate.minusDays(1), diagnosisDate.plusDays(1));

        return diagnoses.stream()
                .filter(d -> d.getDiagnosisCode().equals(diagnosisCode))
                .findFirst()
                .orElse(null);
    }

    /**
     * 处理慢病自动建档
     */
    private ChronicDiseaseAutoCreateDTO handleChronicDiseaseProfiling(CdrDiagnosis diagnosis,
                                                                      CdrPatientMaster patient) {
        List<ChronicDiseaseRuleConfig.ChronicDiseaseMatchResult> chronicMatches =
                identifyChronicDisease(diagnosis.getDiagnosisCode());

        if (chronicMatches.isEmpty()) {
            return ChronicDiseaseAutoCreateDTO.notTriggered();
        }

        // 获取关联的健康档案ID
        List<CdrHealthProfileLink> links = cdrHealthProfileLinkRepository
                .findByPatientIdAndVerified(patient.getPatientId(), true);

        if (links.isEmpty()) {
            return ChronicDiseaseAutoCreateDTO.failure(
                    chronicMatches.get(0).getTypeCode(),
                    chronicMatches.get(0).getTypeName(),
                    diagnosis.getDiagnosisCode(),
                    "未找到关联的健康档案"
            );
        }

        Long healthProfileId = links.get(0).getHealthProfileId();

        // 检查是否已存在该慢病档案
        ChronicDiseaseRuleConfig.ChronicDiseaseMatchResult chronicMatch = chronicMatches.get(0);
        List<PatientDisease> existingDiseases = patientDiseaseRepository
                .findByUserIdAndIsActiveTrue(healthProfileId);

        for (PatientDisease existing : existingDiseases) {
            // 这里假设diseaseId存储了慢病类型编码，实际可能需要根据业务调整
            if (existing.getNotes() != null &&
                existing.getNotes().contains(chronicMatch.getTypeCode())) {
                return ChronicDiseaseAutoCreateDTO.alreadyExists(
                        chronicMatch.getTypeCode(),
                        chronicMatch.getTypeName(),
                        existing.getId()
                );
            }
        }

        // 创建新的慢病档案
        try {
            PatientDisease patientDisease = createPatientDisease(
                    healthProfileId,
                    chronicMatch,
                    diagnosis
            );
            PatientDisease savedDisease = patientDiseaseRepository.save(patientDisease);

            log.info("慢病自动建档成功: patientId={}, chronicType={}, diseaseId={}",
                    patient.getPatientId(), chronicMatch.getTypeCode(), savedDisease.getId());

            return ChronicDiseaseAutoCreateDTO.success(
                    chronicMatch.getTypeCode(),
                    chronicMatch.getTypeName(),
                    diagnosis.getDiagnosisCode(),
                    savedDisease.getId()
            );
        } catch (Exception e) {
            log.error("慢病自动建档失败: patientId={}, chronicType={}",
                    patient.getPatientId(), chronicMatch.getTypeCode(), e);
            return ChronicDiseaseAutoCreateDTO.failure(
                    chronicMatch.getTypeCode(),
                    chronicMatch.getTypeName(),
                    diagnosis.getDiagnosisCode(),
                    e.getMessage()
            );
        }
    }

    /**
     * 创建患者慢病记录
     */
    private PatientDisease createPatientDisease(Long userId,
                                                ChronicDiseaseRuleConfig.ChronicDiseaseMatchResult chronicMatch,
                                                CdrDiagnosis diagnosis) {
        PatientDisease disease = new PatientDisease();
        disease.setUserId(userId);
        // 这里需要根据实际的diseaseType表来设置diseaseId
        // 暂时设置为null，需要根据实际业务调整
        disease.setDiseaseId(null);
        disease.setDiagnosisDate(diagnosis.getDiagnosisDate());
        disease.setDiagnosisStatus("CONFIRMED");
        disease.setSeverity("UNKNOWN");
        disease.setIsActive(true);
        disease.setNotes("Auto-created from CDR diagnosis. Chronic type: " + chronicMatch.getTypeCode());
        disease.setDiagnosedBy(diagnosis.getDoctorName());
        disease.setFirstDiagnosedAt(LocalDateTime.now());

        return disease;
    }

    /**
     * 转换为实体
     */
    private CdrDiagnosis convertToEntity(CdrDiagnosisSyncDTO dto) {
        CdrDiagnosis entity = new CdrDiagnosis();
        BeanUtils.copyProperties(dto, entity);
        entity.setDiagnosisId(generateDiagnosisId());
        return entity;
    }

    /**
     * 转换为响应DTO
     */
    private CdrDiagnosisResponseDTO convertToResponseDTO(CdrDiagnosis entity) {
        CdrDiagnosisResponseDTO dto = CdrDiagnosisResponseDTO.builder()
                .id(entity.getId())
                .diagnosisId(entity.getDiagnosisId())
                .patientId(entity.getPatientId())
                .visitId(entity.getVisitId())
                .visitType(entity.getVisitType())
                .diagnosisCode(entity.getDiagnosisCode())
                .diagnosisName(entity.getDiagnosisName())
                .diagnosisType(entity.getDiagnosisType())
                .diagnosisTypeDesc(getDiagnosisTypeDesc(entity.getDiagnosisType()))
                .diagnosisDate(entity.getDiagnosisDate())
                .doctorCode(entity.getDoctorCode())
                .doctorName(entity.getDoctorName())
                .isChronicDisease(chronicDiseaseRuleConfig.isChronicDisease(entity.getDiagnosisCode()))
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();

        // 设置慢病类型
        if (dto.getIsChronicDisease()) {
            List<ChronicDiseaseRuleConfig.ChronicDiseaseMatchResult> matches =
                    identifyChronicDisease(entity.getDiagnosisCode());
            if (!matches.isEmpty()) {
                dto.setChronicDiseaseType(matches.get(0).getTypeCode());
            }
        }

        return dto;
    }

    /**
     * 生成诊断ID
     */
    private String generateDiagnosisId() {
        return "DX-" + LocalDateTime.now().format(ID_DATE_FORMATTER) + "-" +
                UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    /**
     * 标准化ICD编码
     */
    private String normalizeIcdCode(String icdCode) {
        if (icdCode == null) {
            return null;
        }
        return icdCode.toUpperCase().replace(".", "").replace(" ", "").trim();
    }

    /**
     * 验证ICD编码格式
     */
    private boolean isValidIcdFormat(String icdCode) {
        if (icdCode == null || icdCode.length() < 3) {
            return false;
        }

        // ICD-10格式：字母开头 + 数字
        char firstChar = icdCode.charAt(0);
        if (!Character.isLetter(firstChar)) {
            return false;
        }

        for (int i = 1; i < Math.min(4, icdCode.length()); i++) {
            if (!Character.isDigit(icdCode.charAt(i))) {
                return false;
            }
        }

        return true;
    }

    /**
     * 获取诊断类型描述
     */
    private String getDiagnosisTypeDesc(String diagnosisType) {
        if (diagnosisType == null) {
            return "未知";
        }
        return switch (diagnosisType) {
            case "PRIMARY" -> "主要诊断";
            case "SECONDARY" -> "次要诊断";
            case "DIFFERENTIAL" -> "鉴别诊断";
            case "ADMISSION" -> "入院诊断";
            case "DISCHARGE" -> "出院诊断";
            default -> "未知";
        };
    }
}
