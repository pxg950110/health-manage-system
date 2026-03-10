package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.AutoCreateRequestDTO;
import com.health.usercenter.management.dto.AutoCreateResultDTO;
import com.health.usercenter.management.dto.PendingDiagnosisDTO;
import com.health.usercenter.management.entity.*;
import com.health.usercenter.management.repository.*;
import com.health.usercenter.management.service.ChronicDiseaseAutoCreateService;
import com.health.usercenter.management.service.ChronicDiseaseService;
import com.health.usercenter.management.service.IcdCodeMatcher;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 慢病自动建档服务实现类
 * <p>
 * 实现慢病档案自动创建的业务逻辑，包括：
 * <ul>
 *   <li>监听诊断数据变更，判断是否为慢病诊断</li>
 *   <li>检查患者是否已存在慢病档案</li>
 *   <li>自动创建慢病档案</li>
 *   <li>生成初始随访计划</li>
 *   <li>记录建档日志</li>
 * </ul>
 * </p>
 *
 * @author Health Management System
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChronicDiseaseAutoCreateServiceImpl implements ChronicDiseaseAutoCreateService {

    private final IcdCodeMatcher icdCodeMatcher;
    private final ChronicDiseaseService chronicDiseaseService;
    private final AutoCreateLogRepository autoCreateLogRepository;
    private final OutpatientDiagnosisRepository outpatientDiagnosisRepository;
    private final OutpatientVisitRepository outpatientVisitRepository;
    private final PatientRepository patientRepository;
    private final ChronicDiseaseRecordRepository chronicDiseaseRecordRepository;
    private final DiseaseTypeRepository diseaseTypeRepository;
    private final FollowUpRecordRepository followUpRecordRepository;

    /**
     * 自动建档功能启用状态
     */
    private volatile boolean autoCreateEnabled = true;

    /**
     * 根据诊断ID自动创建慢病档案
     *
     * @param diagnosisId 诊断ID
     * @param source      建档触发源
     * @return 建档结果
     */
    @Override
    @Transactional(rollbackOn = Exception.class)
    public AutoCreateResultDTO autoCreateByDiagnosis(Long diagnosisId, AutoCreateLog.Source source) {
        if (!autoCreateEnabled && source != AutoCreateLog.Source.MANUAL) {
            log.debug("自动建档功能已禁用，跳过诊断ID: {}", diagnosisId);
            return AutoCreateResultDTO.skipped("自动建档功能已禁用", null);
        }

        long startTime = System.currentTimeMillis();

        // 查询诊断信息
        OutpatientDiagnosis diagnosis = outpatientDiagnosisRepository.findById(diagnosisId)
                .orElse(null);

        if (diagnosis == null) {
            log.warn("诊断记录不存在，ID: {}", diagnosisId);
            return AutoCreateResultDTO.failed("诊断记录不存在", "DIAGNOSIS_NOT_FOUND", null);
        }

        // 查询患者信息
        Patient patient = patientRepository.findById(diagnosis.getPatientId())
                .orElse(null);

        if (patient == null) {
            log.warn("患者不存在，ID: {}", diagnosis.getPatientId());
            return AutoCreateResultDTO.failed("患者不存在", "PATIENT_NOT_FOUND", null);
        }

        // 创建建档日志（待处理状态）
        AutoCreateLog autoCreateLog = this.createLog(
                patient.getId(),
                diagnosis.getId(),
                diagnosis.getDiagnosisCode(),
                diagnosis.getDiagnosisName(),
                source,
                AutoCreateLog.Status.PENDING
        );

        try {
            // 判断是否为慢病诊断
            if (!icdCodeMatcher.isChronicDisease(diagnosis.getDiagnosisCode())) {
                log.info("诊断非慢病诊断，跳过建档。患者: {}, 诊断: {}",
                        patient.getPatientNo(), diagnosis.getDiagnosisName());
                updateLog(autoCreateLog.getId(), AutoCreateLog.Status.SKIPPED, null,
                        "非慢病诊断", System.currentTimeMillis() - startTime);
                return AutoCreateResultDTO.skipped("非慢病诊断", autoCreateLog.getId());
            }

            // 检查是否已存在建档日志（避免重复建档）
            if (autoCreateLogRepository.existsSuccessfulRecord(patient.getId(), diagnosis.getDiagnosisCode())) {
                log.info("患者已建档成功，跳过。患者: {}, 诊断: {}",
                        patient.getPatientNo(), diagnosis.getDiagnosisName());

                // 查找已有的建档日志获取档案ID
                List<AutoCreateLog> existingLogs = autoCreateLogRepository
                        .findByPatientIdAndStatus(patient.getId(), "SUCCESS");
                Long existingRecordId = existingLogs.stream()
                        .filter(l -> diagnosis.getDiagnosisCode().equals(l.getDiagnosisCode()))
                        .map(AutoCreateLog::getChronicRecordId)
                        .findFirst()
                        .orElse(null);

                updateLog(autoCreateLog.getId(), AutoCreateLog.Status.EXISTS, existingRecordId,
                        "已存在相同类型的慢病档案", System.currentTimeMillis() - startTime);
                return AutoCreateResultDTO.exists(existingRecordId, patient.getId(), patient.getName(),
                        diagnosis.getDiagnosisCode(), diagnosis.getDiagnosisName(), autoCreateLog.getId());
            }

            // 创建慢病档案
            ChronicDiseaseRecord record = createChronicRecord(patient, diagnosis);

            // 生成初始随访计划
            createInitialFollowUpPlan(record);

            long duration = System.currentTimeMillis() - startTime;

            // 更新建档日志为成功状态
            updateLog(autoCreateLog.getId(), AutoCreateLog.Status.SUCCESS, record.getId(),
                    null, duration);

            log.info("慢病档案创建成功。患者: {}, 诊断: {}, 档案ID: {}",
                    patient.getPatientNo(), diagnosis.getDiagnosisName(), record.getId());

            return AutoCreateResultDTO.success(
                    record.getId(),
                    patient.getId(),
                    patient.getName(),
                    diagnosis.getDiagnosisCode(),
                    diagnosis.getDiagnosisName(),
                    autoCreateLog.getId()
            );

        } catch (Exception e) {
            log.error("创建慢病档案失败。患者ID: {}, 诊断ID: {}, 错误: {}",
                    patient.getId(), diagnosisId, e.getMessage(), e);

            long duration = System.currentTimeMillis() - startTime;
            updateLog(autoCreateLog.getId(), AutoCreateLog.Status.FAILED, null,
                    e.getMessage(), duration);

            return AutoCreateResultDTO.failed(
                    "创建慢病档案失败: " + e.getMessage(),
                    "CREATE_FAILED",
                    autoCreateLog.getId()
            );
        }
    }

    /**
     * 创建慢病档案
     *
     * @param patient   患者信息
     * @param diagnosis 诊断信息
     * @return 慢病档案
     */
    private ChronicDiseaseRecord createChronicRecord(Patient patient, OutpatientDiagnosis diagnosis) {
        // 匹配慢病类型
        String diseaseCategory = icdCodeMatcher.matchChronicType(diagnosis.getDiagnosisCode());
        Integer followUpFrequency = icdCodeMatcher.getDefaultFollowUpDays(diagnosis.getDiagnosisCode());

        // 查询疾病类型
        DiseaseType diseaseType = diseaseTypeRepository.findAll().stream()
                .filter(dt -> diagnosis.getDiagnosisCode().equals(dt.getIcdCode()) ||
                               diseaseCategory != null && diseaseCategory.equals(dt.getCategory()))
                .findFirst()
                .orElse(null);

        // 创建慢病档案
        ChronicDiseaseRecord record = new ChronicDiseaseRecord();
        record.setPatientId(patient.getId());
        record.setPatientName(patient.getName());
        record.setPatientNo(patient.getPatientNo());
        record.setDiseaseTypeId(diseaseType != null ? diseaseType.getId() : null);
        record.setDiseaseName(diagnosis.getDiagnosisName());
        record.setDiseaseCategory(diseaseCategory);
        record.setIcdCode(diagnosis.getDiagnosisCode());
        record.setDiagnosisDate(diagnosis.getDiagnosisDate() != null ?
                diagnosis.getDiagnosisDate() : LocalDate.now());
        record.setFollowUpFrequency(followUpFrequency);

        // 计算下次随访日期
        if (followUpFrequency != null) {
            record.setNextFollowUp(LocalDate.now().plusDays(followUpFrequency));
        }

        return chronicDiseaseService.create(record);
    }

    /**
     * 生成初始随访计划
     *
     * @param record 慢病档案
     */
    private void createInitialFollowUpPlan(ChronicDiseaseRecord record) {
        if (record.getFollowUpFrequency() == null || record.getFollowUpFrequency() <= 0) {
            return;
        }

        // 创建初始随访记录
        FollowUpRecord followUp = new FollowUpRecord();
        followUp.setChronicRecordId(record.getId());
        followUp.setPatientId(record.getPatientId());
        followUp.setFollowUpType("INITIAL");
        followUp.setFollowUpDate(LocalDateTime.now());
        followUp.setConditionAssessment("stable");
        followUp.setNextPlan("请于" + record.getNextFollowUp() + "进行首次随访");

        followUpRecordRepository.save(followUp);

        log.debug("创建初始随访计划。档案ID: {}, 首次随访日期: {}",
                record.getId(), record.getNextFollowUp());
    }

    /**
     * 批量处理待建档诊断
     *
     * @param limit 最大处理数量
     * @return 建档结果列表
     */
    @Override
    @Transactional(rollbackOn = Exception.class)
    public List<AutoCreateResultDTO> processPendingDiagnoses(int limit) {
        log.info("开始批量处理待建档诊断，最大数量: {}", limit);

        // 查询最近指定天数的诊断
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(7);

        List<OutpatientDiagnosis> diagnoses = outpatientDiagnosisRepository.findAll();

        List<AutoCreateResultDTO> results = new ArrayList<>();
        int processed = 0;

        for (OutpatientDiagnosis diagnosis : diagnoses) {
            if (processed >= limit) {
                break;
            }

            // 只处理最近7天的诊断
            if (diagnosis.getDiagnosisDate() != null &&
                    diagnosis.getDiagnosisDate().isBefore(startDate)) {
                continue;
            }

            // 检查是否已处理
            if (autoCreateLogRepository.existsByDiagnosisId(diagnosis.getId())) {
                continue;
            }

            // 尝试建档
            AutoCreateResultDTO result = autoCreateByDiagnosis(
                    diagnosis.getId(),
                    AutoCreateLog.Source.SCHEDULED
            );
            results.add(result);
            processed++;
        }

        log.info("批量处理完成，共处理{}条诊断", processed);
        return results;
    }

    /**
     * 手动触发建档
     *
     * @param request    建档请求
     * @param operatorId 操作人ID
     * @return 建档结果
     */
    @Override
    @Transactional(rollbackOn = Exception.class)
    public AutoCreateResultDTO manualCreate(AutoCreateRequestDTO request, Long operatorId) {
        log.info("手动触发建档。患者ID: {}, 操作人ID: {}", request.getPatientId(), operatorId);

        // 验证患者存在
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElse(null);

        if (patient == null) {
            return AutoCreateResultDTO.failed("患者不存在", "PATIENT_NOT_FOUND", null);
        }

        // 如果指定了诊断ID，使用诊断信息
        String diagnosisCode = request.getDiagnosisCode();
        String diagnosisName = request.getDiagnosisName();

        if (request.getDiagnosisId() != null) {
            OutpatientDiagnosis diagnosis = outpatientDiagnosisRepository
                    .findById(request.getDiagnosisId())
                    .orElse(null);

            if (diagnosis != null) {
                diagnosisCode = diagnosis.getDiagnosisCode();
                diagnosisName = diagnosis.getDiagnosisName();
            }
        }

        // 验证诊断信息
        if (!StringUtils.hasText(diagnosisCode)) {
            return AutoCreateResultDTO.failed("诊断编码不能为空", "MISSING_DIAGNOSIS_CODE", null);
        }

        if (!StringUtils.hasText(diagnosisName)) {
            return AutoCreateResultDTO.failed("诊断名称不能为空", "MISSING_DIAGNOSIS_NAME", null);
        }

        // 创建建档日志
        AutoCreateLog autoCreateLog = this.createLog(
                patient.getId(),
                request.getDiagnosisId(),
                diagnosisCode,
                diagnosisName,
                AutoCreateLog.Source.MANUAL,
                AutoCreateLog.Status.PENDING
        );

        // 设置操作人信息
        autoCreateLog.setOperatorId(operatorId);
        autoCreateLogRepository.save(autoCreateLog);

        try {
            // 检查是否为慢病诊断
            if (!icdCodeMatcher.isChronicDisease(diagnosisCode)) {
                updateLog(autoCreateLog.getId(), AutoCreateLog.Status.SKIPPED, null,
                        "非慢病诊断", null);
                return AutoCreateResultDTO.skipped("非慢病诊断", autoCreateLog.getId());
            }

            // 检查是否已存在
            if (hasExistingRecord(patient.getId(), diagnosisCode)) {
                List<ChronicDiseaseRecord> existingRecords = chronicDiseaseRecordRepository
                        .findByPatientId(patient.getId());
                Long existingRecordId = null;
                for (ChronicDiseaseRecord rec : existingRecords) {
                    if (diagnosisCode.equals(rec.getIcdCode())) {
                        existingRecordId = rec.getId();
                        break;
                    }
                }

                updateLog(autoCreateLog.getId(), AutoCreateLog.Status.EXISTS, existingRecordId,
                        "已存在相同类型的慢病档案", null);
                return AutoCreateResultDTO.exists(existingRecordId, patient.getId(),
                        patient.getName(), diagnosisCode, diagnosisName, autoCreateLog.getId());
            }

            // 创建慢病档案
            ChronicDiseaseRecord record = new ChronicDiseaseRecord();
            record.setPatientId(patient.getId());
            record.setPatientName(patient.getName());
            record.setPatientNo(patient.getPatientNo());
            record.setDiseaseTypeId(request.getDiseaseTypeId());
            record.setDiseaseName(diagnosisName);

            // 匹配慢病类型
            String diseaseCategory = icdCodeMatcher.matchChronicType(diagnosisCode);
            record.setDiseaseCategory(diseaseCategory);
            record.setIcdCode(diagnosisCode);

            // 设置诊断信息
            if (StringUtils.hasText(request.getDiagnosisDate())) {
                try {
                    record.setDiagnosisDate(LocalDate.parse(request.getDiagnosisDate()));
                } catch (Exception e) {
                    record.setDiagnosisDate(LocalDate.now());
                }
            } else {
                record.setDiagnosisDate(LocalDate.now());
            }

            record.setDiagnosisHospital(request.getDiagnosisHospital());
            record.setDiagnosisDoctor(request.getDiagnosisDoctor());

            // 设置随访频率
            Integer followUpFrequency = icdCodeMatcher.getDefaultFollowUpDays(diagnosisCode);
            record.setFollowUpFrequency(followUpFrequency);
            if (followUpFrequency != null) {
                record.setNextFollowUp(LocalDate.now().plusDays(followUpFrequency));
            }

            record = chronicDiseaseService.create(record);

            // 生成初始随访计划
            if (Boolean.TRUE.equals(request.getImmediate())) {
                createInitialFollowUpPlan(record);
            }

            updateLog(autoCreateLog.getId(), AutoCreateLog.Status.SUCCESS, record.getId(), null, null);

            return AutoCreateResultDTO.success(
                    record.getId(),
                    patient.getId(),
                    patient.getName(),
                    diagnosisCode,
                    diagnosisName,
                    autoCreateLog.getId()
            );

        } catch (Exception e) {
            log.error("手动建档失败: {}", e.getMessage(), e);
            updateLog(autoCreateLog.getId(), AutoCreateLog.Status.FAILED, null,
                    e.getMessage(), null);
            return AutoCreateResultDTO.failed("建档失败: " + e.getMessage(),
                    "CREATE_FAILED", autoCreateLog.getId());
        }
    }

    /**
     * 检查诊断是否为慢病诊断
     *
     * @param diagnosisCode 诊断编码
     * @return 是否为慢病诊断
     */
    @Override
    public boolean isChronicDiagnosis(String diagnosisCode) {
        return icdCodeMatcher.isChronicDisease(diagnosisCode);
    }

    /**
     * 根据ICD编码匹配慢病类型
     *
     * @param diagnosisCode 诊断编码
     * @return 慢病类型分类
     */
    @Override
    public String matchChronicType(String diagnosisCode) {
        return icdCodeMatcher.matchDiseaseType(diagnosisCode);
    }

    /**
     * 检查患者是否已存在指定类型的慢病档案
     *
     * @param patientId     患者ID
     * @param diagnosisCode 诊断编码
     * @return 是否已存在
     */
    @Override
    public boolean hasExistingRecord(Long patientId, String diagnosisCode) {
        List<ChronicDiseaseRecord> records = chronicDiseaseRecordRepository
                .findByPatientId(patientId);

        // 匹配慢病类型
        String diseaseCategory = icdCodeMatcher.matchDiseaseType(diagnosisCode);

        return records.stream()
                .anyMatch(r -> r.getIcdCode() != null && r.getIcdCode().equals(diagnosisCode) ||
                               diseaseCategory != null && diseaseCategory.equals(r.getDiseaseCategory()));
    }

    /**
     * 查询待建档诊断列表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param limit     最大数量
     * @return 待建档诊断列表
     */
    @Override
    public List<PendingDiagnosisDTO> getPendingDiagnoses(LocalDate startDate, LocalDate endDate, int limit) {
        // 如果未指定日期范围，使用默认值（最近7天）
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(7);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        // 查询所有诊断（实际项目中应添加日期范围查询条件）
        List<OutpatientDiagnosis> diagnoses = outpatientDiagnosisRepository.findAll();

        List<PendingDiagnosisDTO> result = new ArrayList<>();

        for (OutpatientDiagnosis diagnosis : diagnoses) {
            if (result.size() >= limit) {
                break;
            }

            // 只处理指定日期范围内的诊断
            if (diagnosis.getDiagnosisDate() != null &&
                    (diagnosis.getDiagnosisDate().isBefore(startDate) ||
                     diagnosis.getDiagnosisDate().isAfter(endDate))) {
                continue;
            }

            // 检查是否为慢病诊断
            if (!icdCodeMatcher.isChronicDisease(diagnosis.getDiagnosisCode())) {
                continue;
            }

            // 检查是否已建档
            if (autoCreateLogRepository.existsSuccessfulRecord(
                    diagnosis.getPatientId(), diagnosis.getDiagnosisCode())) {
                continue;
            }

            // 查询患者信息
            Patient patient = patientRepository.findById(diagnosis.getPatientId()).orElse(null);
            if (patient == null) {
                continue;
            }

            // 匹配慢病类型
            String chronicCategory = icdCodeMatcher.matchChronicType(diagnosis.getDiagnosisCode());
            Integer followUpDays = icdCodeMatcher.getDefaultFollowUpDays(diagnosis.getDiagnosisCode());

            PendingDiagnosisDTO dto = PendingDiagnosisDTO.builder()
                    .id(diagnosis.getId())
                    .visitId(diagnosis.getVisitId())
                    .patientId(diagnosis.getPatientId())
                    .patientName(patient.getName())
                    .patientNo(patient.getPatientNo())
                    .diagnosisType(diagnosis.getDiagnosisType())
                    .diagnosisCode(diagnosis.getDiagnosisCode())
                    .diagnosisName(diagnosis.getDiagnosisName())
                    .diagnosisDate(diagnosis.getDiagnosisDate())
                    .isChronic(true)
                    .chronicCategory(chronicCategory)
                    .hasRecord(false)
                    .canCreate(true)
                    .build();

            result.add(dto);
        }

        log.info("查询到{}条待建档诊断", result.size());
        return result;
    }

    /**
     * 查询建档日志
     *
     * @param patientId 患者ID
     * @param status    建档状态
     * @param source    触发源
     * @param page      页码
     * @param size      每页大小
     * @return 建档日志分页结果
     */
    @Override
    public Page<AutoCreateLog> getLogs(Long patientId, String status, String source, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        if (patientId != null && status != null) {
            List<AutoCreateLog> list = autoCreateLogRepository.findByPatientIdAndStatus(patientId, status)
                    .stream()
                    .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                    .collect(java.util.stream.Collectors.toList());
            return new org.springframework.data.domain.PageImpl<>(list, pageable, list.size());
        }

        if (patientId != null) {
            return autoCreateLogRepository.findByPatientId(patientId, pageable);
        }

        if (status != null) {
            return autoCreateLogRepository.findByStatus(status, pageable);
        }

        if (source != null) {
            return autoCreateLogRepository.findBySource(source, pageable);
        }

        return autoCreateLogRepository.findAll(pageable);
    }

    /**
     * 根据ID查询建档日志
     *
     * @param logId 日志ID
     * @return 建档日志
     */
    @Override
    public AutoCreateLog getLogById(Long logId) {
        return autoCreateLogRepository.findById(logId).orElse(null);
    }

    /**
     * 创建建档日志
     *
     * @param patientId     患者ID
     * @param diagnosisId   诊断ID
     * @param diagnosisCode 诊断编码
     * @param diagnosisName 诊断名称
     * @param source        触发源
     * @param status        建档状态
     * @return 建档日志
     */
    @Override
    @Transactional
    public AutoCreateLog createLog(Long patientId, Long diagnosisId, String diagnosisCode,
                                    String diagnosisName, AutoCreateLog.Source source,
                                    AutoCreateLog.Status status) {
        // 查询患者信息
        Patient patient = patientRepository.findById(patientId).orElse(null);

        AutoCreateLog log = new AutoCreateLog();
        log.setPatientId(patientId);
        if (patient != null) {
            log.setPatientName(patient.getName());
            log.setPatientNo(patient.getPatientNo());
        }
        log.setDiagnosisId(diagnosisId);
        log.setDiagnosisCode(diagnosisCode);
        log.setDiagnosisName(diagnosisName);
        log.setSource(source.name());
        log.setStatus(status.name());

        return autoCreateLogRepository.save(log);
    }

    /**
     * 更新建档日志
     *
     * @param logId            日志ID
     * @param status           建档状态
     * @param chronicRecordId  慢病档案ID
     * @param errorMessage     错误消息
     * @param durationMs       处理耗时
     */
    @Override
    @Transactional
    public void updateLog(Long logId, AutoCreateLog.Status status, Long chronicRecordId,
                           String errorMessage, Long durationMs) {
        AutoCreateLog log = autoCreateLogRepository.findById(logId).orElse(null);
        if (log != null) {
            log.setStatus(status.name());
            log.setChronicRecordId(chronicRecordId);
            log.setErrorMessage(errorMessage);
            log.setDurationMs(durationMs);
            autoCreateLogRepository.save(log);
        }
    }

    /**
     * 启用自动建档功能
     */
    @Override
    public void enableAutoCreate() {
        this.autoCreateEnabled = true;
        log.info("自动建档功能已启用");
    }

    /**
     * 禁用自动建档功能
     */
    @Override
    public void disableAutoCreate() {
        this.autoCreateEnabled = false;
        log.info("自动建档功能已禁用");
    }

    /**
     * 检查自动建档功能是否启用
     *
     * @return 是否启用
     */
    @Override
    public boolean isAutoCreateEnabled() {
        return autoCreateEnabled;
    }

    /**
     * 刷新ICD编码匹配配置
     */
    @Override
    public void refreshMatcherConfig() {
        icdCodeMatcher.reload();
        log.info("ICD编码匹配配置已刷新");
    }

    /**
     * 获取所有支持的慢病类型
     *
     * @return 慢病类型列表
     */
    @Override
    public List<IcdCodeMatcher.ChronicDiseaseTypeInfo> getSupportedTypes() {
        return icdCodeMatcher.getAllChronicTypes();
    }

    /**
     * 删除指定日期之前的日志
     *
     * @param beforeDate 日期
     * @return 删除数量
     */
    @Override
    @Transactional
    public int cleanOldLogs(LocalDate beforeDate) {
        LocalDateTime beforeDateTime = beforeDate.atStartOfDay();
        int count = autoCreateLogRepository.deleteOldLogs(beforeDateTime);
        log.info("删除了{}条旧日志，日期之前: {}", count, beforeDate);
        return count;
    }

    /**
     * 统计建档数据
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 统计结果
     */
    @Override
    public Map<String, Object> getStatistics(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> stats = new HashMap<>();

        LocalDateTime startDateTime = startDate != null ? startDate.atStartOfDay() :
                LocalDateTime.now().minusDays(30);
        LocalDateTime endDateTime = endDate != null ? endDate.atTime(23, 59, 59) :
                LocalDateTime.now();

        // 统计建档成功数量
        long successCount = autoCreateLogRepository.countSuccessfulBetween(startDateTime, endDateTime);

        // 统计建档失败数量
        long failedCount = autoCreateLogRepository.countFailedBetween(startDateTime, endDateTime);

        // 统计各状态数量
        long totalPending = autoCreateLogRepository.countByStatus("PENDING");
        long totalSuccess = autoCreateLogRepository.countByStatus("SUCCESS");
        long totalFailed = autoCreateLogRepository.countByStatus("FAILED");
        long totalExists = autoCreateLogRepository.countByStatus("EXISTS");
        long totalSkipped = autoCreateLogRepository.countByStatus("SKIPPED");

        // 统计触发源数量
        long autoCount = autoCreateLogRepository.countBySource("AUTO");
        long manualCount = autoCreateLogRepository.countBySource("MANUAL");
        long scheduledCount = autoCreateLogRepository.countBySource("SCHEDULED");

        stats.put("periodSuccessCount", successCount);
        stats.put("periodFailedCount", failedCount);
        stats.put("totalPending", totalPending);
        stats.put("totalSuccess", totalSuccess);
        stats.put("totalFailed", totalFailed);
        stats.put("totalExists", totalExists);
        stats.put("totalSkipped", totalSkipped);
        stats.put("autoCount", autoCount);
        stats.put("manualCount", manualCount);
        stats.put("scheduledCount", scheduledCount);
        stats.put("autoCreateEnabled", autoCreateEnabled);

        return stats;
    }
}

