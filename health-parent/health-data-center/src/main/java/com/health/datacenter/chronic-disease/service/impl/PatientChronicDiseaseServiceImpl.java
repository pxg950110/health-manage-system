package com.health.datacenter.chronicdisease.service.impl;

import com.health.common.dto.PageResult;
import com.health.common.exception.BusinessException;
import com.health.datacenter.chronicdisease.dto.*;
import com.health.datacenter.chronicdisease.entity.ChronicDiseaseConfig;
import com.health.datacenter.chronicdisease.entity.PatientChronicDiseaseRecord;
import com.health.datacenter.chronicdisease.entity.FollowUpRecord;
import com.health.datacenter.chronicdisease.repository.ChronicDiseaseConfigRepository;
import com.health.datacenter.chronicdisease.repository.PatientChronicDiseaseRecordRepository;
import com.health.datacenter.chronicdisease.repository.FollowUpRecordRepository;
import com.health.datacenter.chronicdisease.service.PatientChronicDiseaseService;
import com.health.datacenter.data.repository.CdrDiagnosisRepository;
import com.health.datacenter.data.repository.CdrLabReportRepository;
import com.health.datacenter.data.entity.CdrDiagnosis;
import com.health.datacenter.data.entity.CdrLabReport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 患者专病记录服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PatientChronicDiseaseServiceImpl implements PatientChronicDiseaseService {

    private final PatientChronicDiseaseRecordRepository patientRecordRepository;
    private final ChronicDiseaseConfigRepository configRepository;
    private final CdrDiagnosisRepository diagnosisRepository;
    private final CdrLabReportRepository labReportRepository;
    private final FollowUpRecordRepository followUpRecordRepository;

    // ========== 患者识别 ==========

    @Override
    @Transactional
    public ScanResultDTO scanNewPatients(String diseaseConfigId) {
        ChronicDiseaseConfig config = configRepository.findByConfigId(diseaseConfigId)
                .orElseThrow(() -> new BusinessException("专病配置不存在: " + diseaseConfigId));

        String diseaseCode = config.getCode();
        var identification = config.getPatientIdentification();

        if (identification == null || identification.getPrimaryIcdRanges() == null
                || identification.getPrimaryIcdRanges().isEmpty()) {
            throw new BusinessException("患者识别规则未配置");
        }

        // 获取现有患者EMPI集合
        Set<String> existingEmpis = patientRecordRepository.findByDiseaseCode(diseaseCode).stream()
                .map(PatientChronicDiseaseRecord::getEmpi)
                .collect(Collectors.toSet());

        // 根据ICD范围识别患者
        Set<String> identifiedEmpis = new HashSet<>();
        Map<String, CdrDiagnosis> firstDiagnoses = new HashMap<>();

        for (String icdPrefix : identification.getPrimaryIcdRanges()) {
            List<CdrDiagnosis> diagnoses = diagnosisRepository.findByDiagnosisCodeStartingWith(icdPrefix);

            for (CdrDiagnosis diagnosis : diagnoses) {
                String empi = diagnosis.getEmpi();
                if (!identifiedEmpis.contains(empi)) {
                    identifiedEmpis.add(empi);
                    firstDiagnoses.put(empi, diagnosis);
                } else {
                    // 更新为最早的诊断
                    CdrDiagnosis current = firstDiagnoses.get(empi);
                    if (diagnosis.getDiagnosisDate().compareTo(current.getDiagnosisDate()) < 0) {
                        firstDiagnoses.put(empi, diagnosis);
                    }
                }
            }
        }

        // 创建新患者记录
        int newCount = 0;
        for (String empi : identifiedEmpis) {
            if (!existingEmpis.contains(empi)) {
                CdrDiagnosis firstDiagnosis = firstDiagnoses.get(empi);
                PatientChronicDiseaseRecord record = createPatientRecord(empi, diseaseCode, firstDiagnosis);
                patientRecordRepository.save(record);
                newCount++;
            }
        }

        // 更新现有患者的最新诊断
        for (String empi : identifiedEmpis) {
            if (existingEmpis.contains(empi)) {
                updateLatestDiagnosis(empi, diseaseCode);
            }
        }

        long totalCount = patientRecordRepository.countByDiseaseCode(diseaseCode);

        log.info("扫描专病患者完成: diseaseCode={}, newCount={}, totalCount={}",
                diseaseCode, newCount, totalCount);

        return new ScanResultDTO(newCount, (int) totalCount, LocalDateTime.now().toString());
    }

    @Override
    @Transactional
    public PatientChronicDiseaseRecord refreshPatientData(String empi, String diseaseCode) {
        PatientChronicDiseaseRecord record = patientRecordRepository.findByEmpiAndDiseaseCode(empi, diseaseCode)
                .orElseThrow(() -> new BusinessException("患者记录不存在"));

        // 刷新诊断信息
        updateLatestDiagnosis(empi, diseaseCode);

        // 刷新指标数据
        refreshIndicators(record);

        // 重新计算风险等级
        recalculateRiskLevel(record);

        record.setLastSyncedAt(LocalDateTime.now());
        return patientRecordRepository.save(record);
    }

    @Override
    @Transactional
    public BatchRefreshResultDTO batchRefreshPatientData(String diseaseCode) {
        List<PatientChronicDiseaseRecord> records = patientRecordRepository.findByDiseaseCode(diseaseCode);
        int refreshed = 0;
        List<String> failedEmpis = new ArrayList<>();

        for (PatientChronicDiseaseRecord record : records) {
            try {
                refreshPatientData(record.getEmpi(), diseaseCode);
                refreshed++;
            } catch (Exception e) {
                log.error("刷新患者数据失败: empi={}", record.getEmpi(), e);
                failedEmpis.add(record.getEmpi());
            }
        }

        return new BatchRefreshResultDTO(refreshed, failedEmpis.size(), failedEmpis);
    }

    // ========== 患者列表 ==========

    @Override
    public PageResult<PatientChronicDiseaseDTO> listPatients(PatientQueryRequest request) {
        Sort sort = Sort.by(Sort.Direction.DESC, "updatedAt");
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getPageSize(), sort);

        PatientChronicDiseaseRecord.RiskLevel riskLevel = null;
        if (request.getRiskLevel() != null && !request.getRiskLevel().isEmpty()) {
            try {
                riskLevel = PatientChronicDiseaseRecord.RiskLevel.valueOf(request.getRiskLevel().toUpperCase());
            } catch (IllegalArgumentException ignored) {}
        }

        Page<PatientChronicDiseaseRecord> page = patientRecordRepository.searchPatientRecords(
                request.getDiseaseId(),
                request.getKeyword(),
                riskLevel,
                pageable
        );

        List<PatientChronicDiseaseDTO> dtos = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new PageResult<>(dtos, Long.valueOf(page.getTotalElements()), request.getPage(), request.getPageSize());
    }

    @Override
    public PatientChronicDiseaseDTO getPatientDetail(String empi, String diseaseCode) {
        PatientChronicDiseaseRecord record = patientRecordRepository.findByEmpiAndDiseaseCode(empi, diseaseCode)
                .orElseThrow(() -> new BusinessException("患者记录不存在"));

        PatientChronicDiseaseDTO dto = convertToDTO(record);

        // 获取当前指标
        dto.setCurrentIndicators(getCurrentIndicators(empi, diseaseCode));

        return dto;
    }

    @Override
    public PatientSummaryDTO getPatientSummary(String empi, String diseaseCode) {
        PatientChronicDiseaseRecord record = patientRecordRepository.findByEmpiAndDiseaseCode(empi, diseaseCode)
                .orElseThrow(() -> new BusinessException("患者记录不存在"));

        PatientSummaryDTO summary = new PatientSummaryDTO();
        summary.setEmpi(record.getEmpi());
        summary.setPatientName(record.getPatientName());
        summary.setGender(record.getGender());
        summary.setBirthDate(record.getBirthDate());
        summary.setPhone(record.getPhone());
        summary.setDiseaseCode(record.getDiseaseCode());
        summary.setDiagnosisDate(record.getDiagnosisDate());
        summary.setRiskLevel(record.getRiskLevel().name());
        summary.setFollowUpStatus(record.getFollowUpStatus());

        return summary;
    }

    // ========== 指标数据 ==========

    @Override
    public Map<String, IndicatorValueDTO> getCurrentIndicators(String empi, String diseaseCode) {
        Map<String, IndicatorValueDTO> indicators = new HashMap<>();

        ChronicDiseaseConfig config = configRepository.findByCode(diseaseCode).orElse(null);
        if (config == null || config.getIndicators() == null) {
            return indicators;
        }

        // 获取最近的检验报告
        List<CdrLabReport> labReports = labReportRepository.findByPatientIdOrderByReportDateDesc(empi);

        for (var indicatorDef : config.getIndicators()) {
            if ("lab".equals(indicatorDef.getDataSource()) && indicatorDef.getLabItemCode() != null) {
                IndicatorValueDTO value = extractLabIndicator(labReports, indicatorDef);
                if (value != null) {
                    indicators.put(indicatorDef.getCode(), value);
                }
            }
        }

        return indicators;
    }

    @Override
    public List<IndicatorHistoryDTO> getIndicatorHistory(String empi, String diseaseCode, String indicatorCode, int limit) {
        ChronicDiseaseConfig config = configRepository.findByCode(diseaseCode).orElse(null);
        if (config == null) return new ArrayList<>();

        var indicatorDef = config.getIndicators().stream()
                .filter(i -> indicatorCode.equals(i.getCode()))
                .findFirst()
                .orElse(null);

        if (indicatorDef == null || indicatorDef.getLabItemCode() == null) {
            return new ArrayList<>();
        }

        List<CdrLabReport> labReports = labReportRepository.findByPatientIdOrderByReportDateDesc(empi);

        return labReports.stream()
                .flatMap(report -> report.getResults().stream()
                        .filter(r -> indicatorDef.getLabItemCode().equals(r.getItemCode()))
                        .map(r -> {
                            IndicatorHistoryDTO dto = new IndicatorHistoryDTO();
                            dto.setDate(report.getReportDate() != null ? report.getReportDate().toString() : null);
                            dto.setValue(r.getResultValue());
                            dto.setStatus(determineStatus(r.getResultValue(), indicatorDef));
                            dto.setUnit(r.getResultUnit());
                            dto.setReportId(String.valueOf(report.getId()));
                            return dto;
                        }))
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public IndicatorTrendDTO getIndicatorTrend(String empi, String diseaseCode, String indicatorCode, String period) {
        List<IndicatorHistoryDTO> history = getIndicatorHistory(empi, diseaseCode, indicatorCode, 100);

        if (history.isEmpty()) {
            return null;
        }

        // 计算趋势
        String trend = calculateTrend(history);

        // 计算变化率
        double changeRate = 0;
        if (history.size() >= 2) {
            try {
                double latest = Double.parseDouble(history.get(0).getValue().toString());
                double previous = Double.parseDouble(history.get(1).getValue().toString());
                if (previous != 0) {
                    changeRate = ((latest - previous) / previous) * 100;
                }
            } catch (NumberFormatException ignored) {}
        }

        IndicatorTrendDTO dto = new IndicatorTrendDTO();
        dto.setCode(indicatorCode);
        dto.setTrend(trend);
        dto.setChangeRate(changeRate);
        dto.setData(history.stream()
                .map(h -> {
                    TrendPoint point = new TrendPoint();
                    point.setDate(h.getDate());
                    point.setValue(parseDouble(h.getValue()));
                    point.setStatus(h.getStatus());
                    return point;
                })
                .collect(Collectors.toList()));

        return dto;
    }

    // ========== 历史数据 ==========

    @Override
    public PatientHistoryDTO getPatientHistory(String empi, String diseaseCode, List<String> types, int limit) {
        PatientHistoryDTO history = new PatientHistoryDTO();
        history.setDiagnoses(new ArrayList<>());
        history.setLabReports(new ArrayList<>());
        history.setPrescriptions(new ArrayList<>());
        history.setExamReports(new ArrayList<>());

        if (types == null || types.isEmpty() || types.contains("diagnosis")) {
            List<CdrDiagnosis> diagnoses = diagnosisRepository.findByEmpiOrderByDiagnosisDateDesc(empi);
            history.setDiagnoses(diagnoses.stream()
                    .limit(limit)
                    .map(d -> {
                        DiagnosisHistoryItem item = new DiagnosisHistoryItem();
                        item.setDiagnosisCode(d.getDiagnosisCode());
                        item.setDiagnosisName(d.getDiagnosisName());
                        item.setDiagnosisDate(d.getDiagnosisDate() != null ? d.getDiagnosisDate().toString() : null);
                        item.setDepartment(d.getDeptName());
                        item.setDoctor(d.getDoctorName());
                        item.setVisitType(d.getVisitType());
                        return item;
                    })
                    .collect(Collectors.toList()));
        }

        if (types == null || types.isEmpty() || types.contains("lab")) {
            List<CdrLabReport> labReports = labReportRepository.findByPatientIdOrderByReportDateDesc(empi);
            history.setLabReports(labReports.stream()
                    .limit(limit)
                    .map(r -> {
                        LabHistoryItem item = new LabHistoryItem();
                        item.setReportId(String.valueOf(r.getId()));
                        item.setReportNo(r.getReportNo());
                        item.setExamType(r.getExamType());
                        item.setReportDate(r.getReportDate() != null ? r.getReportDate().toString() : null);
                        item.setAbnormalCount((int) r.getResults().stream().filter(s -> !"N".equals(s.getAbnormalFlag())).count());
                        item.setTotalCount(r.getResults().size());
                        item.setResults(r.getResults().stream()
                                .map(s -> {
                                    LabResultItem result = new LabResultItem();
                                    result.setItemCode(s.getItemCode());
                                    result.setItemName(s.getItemName());
                                    result.setResultValue(s.getResultValue());
                                    result.setUnit(s.getResultUnit());
                                    result.setAbnormalFlag(s.getAbnormalFlag());
                                    result.setReferenceRange(s.getReferenceRange());
                                    return result;
                                })
                                .collect(Collectors.toList()));
                        return item;
                    })
                    .collect(Collectors.toList()));
        }

        return history;
    }

    // ========== 风险评估 ==========

    @Override
    @Transactional
    public void updateRiskLevel(String empi, String diseaseCode, String riskLevel, String reason) {
        PatientChronicDiseaseRecord record = patientRecordRepository.findByEmpiAndDiseaseCode(empi, diseaseCode)
                .orElseThrow(() -> new BusinessException("患者记录不存在"));

        record.setRiskLevel(PatientChronicDiseaseRecord.RiskLevel.valueOf(riskLevel.toUpperCase()));
        patientRecordRepository.save(record);

        log.info("更新患者风险等级: empi={}, diseaseCode={}, riskLevel={}, reason={}",
                empi, diseaseCode, riskLevel, reason);
    }

    @Override
    @Transactional
    public RiskCalculationResultDTO calculateRiskLevels(String diseaseCode) {
        List<PatientChronicDiseaseRecord> records = patientRecordRepository.findByDiseaseCode(diseaseCode);
        int updated = 0;
        Map<String, Long> distribution = new HashMap<>();
        distribution.put("LOW", 0L);
        distribution.put("MEDIUM", 0L);
        distribution.put("HIGH", 0L);

        for (PatientChronicDiseaseRecord record : records) {
            recalculateRiskLevel(record);
            patientRecordRepository.save(record);
            updated++;
            distribution.merge(record.getRiskLevel().name(), 1L, Long::sum);
        }

        return new RiskCalculationResultDTO(updated, distribution);
    }

    // ========== 统计 ==========

    @Override
    public DiseaseStatisticsDTO getStatistics(String diseaseCode, String period) {
        DiseaseStatisticsDTO stats = new DiseaseStatisticsDTO();
        stats.setDiseaseCode(diseaseCode);
        stats.setPeriod(period);

        // 总患者数
        stats.setTotalPatients(patientRecordRepository.countByDiseaseCode(diseaseCode));

        // 新患者数（本月）
        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        stats.setNewPatients(patientRecordRepository.countNewPatients(diseaseCode, monthStart));

        // 风险分布
        List<Object[]> riskStats = patientRecordRepository.countByRiskLevel(diseaseCode);
        Map<String, Long> byRisk = new HashMap<>();
        for (Object[] row : riskStats) {
            byRisk.put(((PatientChronicDiseaseRecord.RiskLevel) row[0]).name(), (Long) row[1]);
        }
        stats.setByRiskLevel(byRisk);

        // 性别分布
        List<Object[]> genderStats = patientRecordRepository.countByGender(diseaseCode);
        Map<String, Long> byGender = new HashMap<>();
        for (Object[] row : genderStats) {
            byGender.put((String) row[0], (Long) row[1]);
        }
        stats.setByGender(byGender);

        // 年龄分布
        List<Object[]> ageStats = patientRecordRepository.countByAgeGroup(diseaseCode);
        Map<String, Long> byAge = new HashMap<>();
        for (Object[] row : ageStats) {
            byAge.put((String) row[0], (Long) row[1]);
        }
        stats.setByAgeGroup(byAge);

        return stats;
    }

    @Override
    public PageResult<PendingFollowUpDTO> getPendingFollowUps(String diseaseCode, int page, int pageSize) {
        String today = LocalDate.now().toString();
        List<PatientChronicDiseaseRecord> duePatients = patientRecordRepository.findOverdueFollowUpPatients(diseaseCode, today);

        List<PendingFollowUpDTO> dtos = duePatients.stream()
                .map(r -> {
                    PendingFollowUpDTO dto = new PendingFollowUpDTO();
                    dto.setEmpi(r.getEmpi());
                    dto.setPatientName(r.getPatientName());
                    dto.setRiskLevel(r.getRiskLevel().name());
                    dto.setNextFollowUpDate(r.getNextFollowUpDate());
                    dto.setOverdue(true);
                    dto.setPhone(r.getPhone());
                    return dto;
                })
                .collect(Collectors.toList());

        return new PageResult<>(dtos, Long.valueOf(dtos.size()), page, pageSize);
    }

    // ========== 随访管理 ==========

    @Override
    public PageResult<FollowUpRecordDTO> getFollowUps(String empi, String diseaseCode, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "followUpDate"));
        Page<FollowUpRecord> records = followUpRecordRepository.findByEmpiAndDiseaseCode(empi, diseaseCode, pageable);

        List<FollowUpRecordDTO> dtos = records.getContent().stream()
                .map(this::convertToFollowUpDTO)
                .collect(Collectors.toList());

        return new PageResult<>(dtos, Long.valueOf(records.getTotalElements()), page, pageSize);
    }

    @Override
    public FollowUpRecordDTO getFollowUpDetail(String empi, String diseaseCode, String followUpId) {
        FollowUpRecord record = followUpRecordRepository.findByFollowUpId(followUpId)
                .orElseThrow(() -> new BusinessException("随访记录不存在"));

        if (!record.getEmpi().equals(empi) || !record.getDiseaseCode().equals(diseaseCode)) {
            throw new BusinessException("随访记录不匹配");
        }

        return convertToFollowUpDTO(record);
    }

    @Override
    @Transactional
    public FollowUpRecordDTO createFollowUp(String empi, FollowUpCreateRequest request, String operator) {
        // 验证患者记录存在
        PatientChronicDiseaseRecord patientRecord = patientRecordRepository
                .findByEmpiAndDiseaseCode(empi, request.getDiseaseCode())
                .orElseThrow(() -> new BusinessException("患者记录不存在"));

        FollowUpRecord record = new FollowUpRecord();
        record.setFollowUpId(generateFollowUpId());
        record.setEmpi(empi);
        record.setDiseaseCode(request.getDiseaseCode());
        record.setFollowUpDate(request.getFollowUpDate());
        record.setFollowUpType(request.getFollowUpType());
        record.setStatus(request.getStatus() != null ? request.getStatus() : "completed");
        record.setFollowUpBy(request.getFollowUpBy());
        record.setSummary(request.getSummary());
        record.setChiefComplaint(request.getChiefComplaint());
        record.setMedicationStatus(request.getMedicationStatus());
        record.setLifestyleAssessment(request.getLifestyleAssessment());
        record.setAdverseReactions(request.getAdverseReactions());
        record.setHealthGuidance(request.getHealthGuidance());
        record.setNextFollowUpDate(request.getNextFollowUpDate());
        record.setReminderEnabled(request.getReminderEnabled() != null ? request.getReminderEnabled() : true);
        record.setCreatedBy(operator);
        record.setCreatedAt(LocalDateTime.now());

        record = followUpRecordRepository.save(record);

        // 更新患者随访状态
        updatePatientFollowUpStatus(patientRecord, request.getNextFollowUpDate());

        log.info("创建随访记录: followUpId={}, empi={}, diseaseCode={}",
                record.getFollowUpId(), empi, request.getDiseaseCode());

        return convertToFollowUpDTO(record);
    }

    @Override
    @Transactional
    public FollowUpRecordDTO updateFollowUp(String empi, String followUpId, FollowUpUpdateRequest request, String operator) {
        FollowUpRecord record = followUpRecordRepository.findByFollowUpId(followUpId)
                .orElseThrow(() -> new BusinessException("随访记录不存在"));

        if (!record.getEmpi().equals(empi)) {
            throw new BusinessException("随访记录不匹配");
        }

        record.setFollowUpDate(request.getFollowUpDate());
        record.setFollowUpType(request.getFollowUpType());
        record.setStatus(request.getStatus());
        record.setFollowUpBy(request.getFollowUpBy());
        record.setSummary(request.getSummary());
        record.setChiefComplaint(request.getChiefComplaint());
        record.setMedicationStatus(request.getMedicationStatus());
        record.setLifestyleAssessment(request.getLifestyleAssessment());
        record.setAdverseReactions(request.getAdverseReactions());
        record.setHealthGuidance(request.getHealthGuidance());
        record.setNextFollowUpDate(request.getNextFollowUpDate());
        record.setReminderEnabled(request.getReminderEnabled());
        record.setUpdatedBy(operator);
        record.setUpdatedAt(LocalDateTime.now());

        record = followUpRecordRepository.save(record);

        // 更新患者随访状态
        if (request.getNextFollowUpDate() != null) {
            PatientChronicDiseaseRecord patientRecord = patientRecordRepository
                    .findByEmpiAndDiseaseCode(empi, request.getDiseaseCode())
                    .orElse(null);
            if (patientRecord != null) {
                updatePatientFollowUpStatus(patientRecord, request.getNextFollowUpDate());
            }
        }

        log.info("更新随访记录: followUpId={}, empi={}", followUpId, empi);

        return convertToFollowUpDTO(record);
    }

    @Override
    @Transactional
    public void deleteFollowUp(String empi, String diseaseCode, String followUpId) {
        FollowUpRecord record = followUpRecordRepository.findByFollowUpId(followUpId)
                .orElseThrow(() -> new BusinessException("随访记录不存在"));

        if (!record.getEmpi().equals(empi) || !record.getDiseaseCode().equals(diseaseCode)) {
            throw new BusinessException("随访记录不匹配");
        }

        followUpRecordRepository.delete(record);

        log.info("删除随访记录: followUpId={}, empi={}", followUpId, empi);
    }

    // ========== 私有方法 ==========

    private PatientChronicDiseaseRecord createPatientRecord(String empi, String diseaseCode, CdrDiagnosis diagnosis) {
        PatientChronicDiseaseRecord record = new PatientChronicDiseaseRecord();
        record.setRecordId(generateRecordId());
        record.setEmpi(empi);
        record.setDiseaseCode(diseaseCode);
        record.setPatientName(diagnosis.getPatientName());
        record.setDiagnosisDate(diagnosis.getDiagnosisDate() != null ? diagnosis.getDiagnosisDate().toString() : null);
        record.setRiskLevel(PatientChronicDiseaseRecord.RiskLevel.LOW);
        record.setStatus(PatientChronicDiseaseRecord.RecordStatus.ACTIVE);
        record.setCreatedAt(LocalDateTime.now());
        return record;
    }

    private void updateLatestDiagnosis(String empi, String diseaseCode) {
        // 实现更新最新诊断逻辑
    }

    private void refreshIndicators(PatientChronicDiseaseRecord record) {
        // 实现刷新指标逻辑
    }

    private void recalculateRiskLevel(PatientChronicDiseaseRecord record) {
        // 根据指标状态计算风险等级
        if (record.getCurrentIndicators() != null) {
            int criticalCount = 0;
            int warningCount = 0;

            for (var indicator : record.getCurrentIndicators().values()) {
                if ("critical".equals(indicator.getStatus())) criticalCount++;
                else if ("warning".equals(indicator.getStatus())) warningCount++;
            }

            if (criticalCount > 0 || warningCount > 1) {
                record.setRiskLevel(PatientChronicDiseaseRecord.RiskLevel.HIGH);
            } else if (warningCount > 0) {
                record.setRiskLevel(PatientChronicDiseaseRecord.RiskLevel.MEDIUM);
            } else {
                record.setRiskLevel(PatientChronicDiseaseRecord.RiskLevel.LOW);
            }
        }
    }

    private void updatePatientFollowUpStatus(PatientChronicDiseaseRecord patientRecord, String nextFollowUpDate) {
        var followUpStatus = patientRecord.getFollowUpStatus();
        if (followUpStatus == null) {
            followUpStatus = new PatientChronicDiseaseRecord.FollowUpStatus();
        }

        followUpStatus.setLastFollowUpDate(LocalDate.now().toString());
        followUpStatus.setNextFollowUpDate(nextFollowUpDate);
        patientRecord.setFollowUpStatus(followUpStatus);

        patientRecordRepository.save(patientRecord);
    }

    private PatientChronicDiseaseDTO convertToDTO(PatientChronicDiseaseRecord record) {
        PatientChronicDiseaseDTO dto = new PatientChronicDiseaseDTO();
        dto.setId(String.valueOf(record.getId()));
        dto.setEmpi(record.getEmpi());
        dto.setDiseaseCode(record.getDiseaseCode());
        dto.setPatientName(record.getPatientName());
        dto.setGender(record.getGender());
        dto.setBirthDate(record.getBirthDate());
        dto.setPhone(record.getPhone());
        dto.setDiagnosisDate(record.getDiagnosisDate());
        dto.setRiskLevel(record.getRiskLevel().name());
        dto.setRiskScore(record.getRiskScore());
        dto.setFollowUpStatus(record.getFollowUpStatus());
        dto.setCreatedAt(record.getCreatedAt());
        dto.setUpdatedAt(record.getUpdatedAt());
        return dto;
    }

    private FollowUpRecordDTO convertToFollowUpDTO(FollowUpRecord record) {
        FollowUpRecordDTO dto = new FollowUpRecordDTO();
        dto.setId(String.valueOf(record.getId()));
        dto.setFollowUpId(record.getFollowUpId());
        dto.setEmpi(record.getEmpi());
        dto.setDiseaseCode(record.getDiseaseCode());
        dto.setFollowUpDate(record.getFollowUpDate());
        dto.setFollowUpType(record.getFollowUpType());
        dto.setStatus(record.getStatus());
        dto.setFollowUpBy(record.getFollowUpBy());
        dto.setSummary(record.getSummary());
        dto.setChiefComplaint(record.getChiefComplaint());
        dto.setMedicationStatus(record.getMedicationStatus());
        dto.setLifestyleAssessment(record.getLifestyleAssessment());
        dto.setAdverseReactions(record.getAdverseReactions());
        dto.setHealthGuidance(record.getHealthGuidance());
        dto.setNextFollowUpDate(record.getNextFollowUpDate());
        dto.setReminderEnabled(record.getReminderEnabled());
        dto.setCreatedAt(record.getCreatedAt());
        dto.setUpdatedAt(record.getUpdatedAt());
        return dto;
    }

    private IndicatorValueDTO extractLabIndicator(List<CdrLabReport> labReports, ChronicDiseaseConfig.IndicatorDefinition def) {
        for (CdrLabReport report : labReports) {
            var result = report.getResults().stream()
                    .filter(r -> def.getLabItemCode().equals(r.getItemCode()))
                    .findFirst();

            if (result.isPresent()) {
                var r = result.get();
                IndicatorValueDTO dto = new IndicatorValueDTO();
                dto.setCode(def.getCode());
                dto.setName(def.getName());
                dto.setValue(r.getResultValue());
                dto.setUnit(r.getResultUnit());
                dto.setDate(report.getReportDate() != null ? report.getReportDate().toString() : null);
                dto.setStatus(determineStatus(r.getResultValue(), def));
                return dto;
            }
        }
        return null;
    }

    private String determineStatus(Object value, ChronicDiseaseConfig.IndicatorDefinition def) {
        if (def.getReferenceRange() == null) return "unknown";

        try {
            double numValue = parseDouble(value);
            Double min = def.getReferenceRange().getMin();
            Double max = def.getReferenceRange().getMax();

            if (min != null && numValue < min) return "warning";
            if (max != null && numValue > max) return "warning";

            return "normal";
        } catch (Exception e) {
            return "unknown";
        }
    }

    private String calculateTrend(List<IndicatorHistoryDTO> history) {
        if (history.size() < 2) return "stable";

        int up = 0, down = 0;
        for (int i = 0; i < history.size() - 1; i++) {
            try {
                double current = parseDouble(history.get(i).getValue());
                double previous = parseDouble(history.get(i + 1).getValue());
                if (current > previous * 1.05) up++;
                else if (current < previous * 0.95) down++;
            } catch (Exception ignored) {}
        }

        if (up > down * 2) return "up";
        if (down > up * 2) return "down";
        return "stable";
    }

    private Double parseDouble(Object value) {
        if (value instanceof Number) return ((Number) value).doubleValue();
        try {
            return Double.parseDouble(value.toString());
        } catch (Exception e) {
            return 0.0;
        }
    }

    private String generateRecordId() {
        return "PCD" + System.currentTimeMillis() + String.format("%04d", new Random().nextInt(10000));
    }

    private String generateFollowUpId() {
        return "FU" + System.currentTimeMillis() + String.format("%04d", new Random().nextInt(10000));
    }
}
