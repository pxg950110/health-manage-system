package com.health.datacenter.chronicdisease.service.impl;

import com.health.common.dto.PageResult;
import com.health.common.exception.BusinessException;
import com.health.datacenter.chronicdisease.dto.*;
import com.health.datacenter.chronicdisease.entity.ChronicDiseaseConfig;
import com.health.datacenter.chronicdisease.entity.PatientChronicDiseaseRecord;
import com.health.datacenter.chronicdisease.repository.ChronicDiseaseConfigRepository;
import com.health.datacenter.chronicdisease.repository.PatientChronicDiseaseRecordRepository;
import com.health.datacenter.chronicdisease.service.PatientChronicDiseaseService;
import com.health.datacenter.cdr.repository.CdrDiagnosisRepository;
import com.health.datacenter.cdr.repository.CdrLabReportRepository;
import com.health.datacenter.cdr.entity.CdrDiagnosis;
import com.health.datacenter.cdr.entity.CdrLabReport;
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
import java.time.temporal.ChronoUnit;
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

        int totalCount = (int) patientRecordRepository.countByDiseaseCode(diseaseCode);

        log.info("扫描专病患者完成: diseaseCode={}, newCount={}, totalCount={}",
                diseaseCode, newCount, totalCount);

        return new ScanResultDTO(newCount, totalCount, LocalDateTime.now().toString());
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
        if (request.getSortBy() != null) {
            sort = Sort.by(
                    "asc".equalsIgnoreCase(request.getSortOrder()) ? Sort.Direction.ASC : Sort.Direction.DESC,
                    request.getSortBy()
            );
        }

        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getPageSize(), sort);

        PatientChronicDiseaseRecord.RiskLevel riskLevel = null;
        if (request.getRiskLevel() != null && !request.getRiskLevel().isEmpty()) {
            try {
                riskLevel = PatientChronicDiseaseRecord.RiskLevel.valueOf(request.getRiskLevel().toUpperCase());
            } catch (IllegalArgumentException ignored) {}
        }

        Page<PatientChronicDiseaseRecord> page = patientRecordRepository.searchPatientRecords(
                request.getDiseaseCode(),
                request.getKeyword(),
                riskLevel,
                pageable
        );

        List<PatientChronicDiseaseDTO> dtos = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new PageResult<>(dtos, page.getTotalElements(), request.getPage(), request.getPageSize());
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

        return PatientSummaryDTO.builder()
                .empi(record.getEmpi())
                .patientName(record.getPatientName())
                .gender(record.getGender())
                .birthDate(record.getBirthDate())
                .phone(record.getPhone())
                .diseaseCode(record.getDiseaseCode())
                .diagnosisDate(record.getDiagnosisDate())
                .riskLevel(record.getRiskLevel().name())
                .build();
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
        List<CdrLabReport> labReports = labReportRepository.findByEmpiOrderByReportDateDesc(empi);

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

        List<CdrLabReport> labReports = labReportRepository.findByEmpiOrderByReportDateDesc(empi);

        return labReports.stream()
                .flatMap(report -> report.getResults().stream()
                        .filter(r -> indicatorDef.getLabItemCode().equals(r.getItemCode()))
                        .map(r -> IndicatorHistoryDTO.builder()
                                .date(report.getReportDate())
                                .value(r.getResultValue())
                                .status(determineStatus(r.getResultValue(), indicatorDef))
                                .unit(r.getResultUnit())
                                .reportId(String.valueOf(report.getId()))
                                .build()))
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

        return IndicatorTrendDTO.builder()
                .code(indicatorCode)
                .trend(trend)
                .changeRate(changeRate)
                .data(history.stream()
                        .map(h -> new TrendDataPoint(h.getDate(),
                                parseDouble(h.getValue()), h.getStatus()))
                        .collect(Collectors.toList()))
                .build();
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
                    .map(d -> DiagnosisHistoryItem.builder()
                            .diagnosisCode(d.getDiagnosisCode())
                            .diagnosisName(d.getDiagnosisName())
                            .diagnosisDate(d.getDiagnosisDate())
                            .department(d.getDeptName())
                            .doctor(d.getDoctorName())
                            .visitType(d.getVisitType())
                            .build())
                    .collect(Collectors.toList()));
        }

        if (types == null || types.isEmpty() || types.contains("lab")) {
            List<CdrLabReport> labReports = labReportRepository.findByEmpiOrderByReportDateDesc(empi);
            history.setLabReports(labReports.stream()
                    .limit(limit)
                    .map(r -> LabHistoryItem.builder()
                            .reportId(String.valueOf(r.getId()))
                            .reportNo(r.getReportNo())
                            .examType(r.getExamType())
                            .reportDate(r.getReportDate())
                            .abnormalCount((int) r.getResults().stream().filter(s -> !"N".equals(s.getAbnormalFlag())).count())
                            .totalCount(r.getResults().size())
                            .results(r.getResults().stream()
                                    .map(s -> LabResultItem.builder()
                                            .itemCode(s.getItemCode())
                                            .itemName(s.getItemName())
                                            .resultValue(s.getResultValue())
                                            .unit(s.getResultUnit())
                                            .abnormalFlag(s.getAbnormalFlag())
                                            .referenceRange(s.getReferenceRange())
                                            .build())
                                    .collect(Collectors.toList()))
                            .build())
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
                .map(r -> PendingFollowUpDTO.builder()
                        .empi(r.getEmpi())
                        .patientName(r.getPatientName())
                        .riskLevel(r.getRiskLevel().name())
                        .nextFollowUpDate(r.getFollowUpStatus() != null ? r.getFollowUpStatus().getNextFollowUpDate() : null)
                        .overdue(true)
                        .phone(r.getPhone())
                        .build())
                .collect(Collectors.toList());

        return new PageResult<>(dtos, (long) dtos.size(), page, pageSize);
    }

    // ========== 私有方法 ==========

    private PatientChronicDiseaseRecord createPatientRecord(String empi, String diseaseCode, CdrDiagnosis diagnosis) {
        PatientChronicDiseaseRecord record = new PatientChronicDiseaseRecord();
        record.setRecordId(generateRecordId());
        record.setEmpi(empi);
        record.setDiseaseCode(diseaseCode);
        record.setPatientName(diagnosis.getPatientName());
        record.setDiagnosisDate(diagnosis.getDiagnosisDate());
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

    private PatientChronicDiseaseDTO convertToDTO(PatientChronicDiseaseRecord record) {
        return PatientChronicDiseaseDTO.builder()
                .id(String.valueOf(record.getId()))
                .recordId(record.getRecordId())
                .empi(record.getEmpi())
                .diseaseCode(record.getDiseaseCode())
                .patientName(record.getPatientName())
                .gender(record.getGender())
                .birthDate(record.getBirthDate())
                .phone(record.getPhone())
                .diagnosisDate(record.getDiagnosisDate())
                .riskLevel(record.getRiskLevel().name())
                .riskScore(record.getRiskScore())
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .build();
    }

    private IndicatorValueDTO extractLabIndicator(List<CdrLabReport> labReports, ChronicDiseaseConfig.IndicatorDefinition def) {
        for (CdrLabReport report : labReports) {
            var result = report.getResults().stream()
                    .filter(r -> def.getLabItemCode().equals(r.getItemCode()))
                    .findFirst();

            if (result.isPresent()) {
                var r = result.get();
                return IndicatorValueDTO.builder()
                        .code(def.getCode())
                        .name(def.getName())
                        .value(r.getResultValue())
                        .unit(r.getResultUnit())
                        .date(report.getReportDate())
                        .status(determineStatus(r.getResultValue(), def))
                        .build();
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
}
