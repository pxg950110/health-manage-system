package com.health.datacenter.data.service.impl;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.config.LabItemReferenceConfig;
import com.health.datacenter.data.dto.*;
import com.health.datacenter.data.entity.CdrLabReport;
import com.health.datacenter.data.entity.CdrLabResult;
import com.health.datacenter.data.entity.CdrPatientMaster;
import com.health.datacenter.data.repository.CdrLabReportRepository;
import com.health.datacenter.data.repository.CdrLabResultRepository;
import com.health.datacenter.data.repository.CdrPatientMasterRepository;
import com.health.datacenter.data.service.CdrLabSyncService;
import com.health.datacenter.data.service.LabReportInterpretationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 检验报告智能解读服务实现类
 * 提供检验报告的智能解读、异常分析、趋势分析和健康建议生成等功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LabReportInterpretationServiceImpl implements LabReportInterpretationService {

    private final CdrLabReportRepository cdrLabReportRepository;
    private final CdrLabResultRepository cdrLabResultRepository;
    private final CdrPatientMasterRepository cdrPatientMasterRepository;
    private final CdrLabSyncService cdrLabSyncService;
    private final LabItemReferenceConfig referenceConfig;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    @Transactional(readOnly = true)
    public LabInterpretationDTO interpretReport(String reportNo) {
        log.info("开始解读检验报告: reportNo={}", reportNo);

        CdrLabReport report = cdrLabReportRepository.findByReportNo(reportNo)
                .orElseThrow(() -> new BusinessException("检验报告不存在: " + reportNo));

        return interpretReport(reportNo, report.getPatientId(), true, true);
    }

    @Override
    @Transactional(readOnly = true)
    public LabInterpretationDTO interpretReport(String reportNo, String patientId,
                                                Boolean includeTrend, Boolean includeAdvice) {
        log.info("开始解读检验报告: reportNo={}, patientId={}, includeTrend={}, includeAdvice={}",
                reportNo, patientId, includeTrend, includeAdvice);

        // 1. 获取报告信息
        CdrLabReport report = cdrLabReportRepository.findByReportNo(reportNo)
                .orElseThrow(() -> new BusinessException("检验报告不存在: " + reportNo));

        // 2. 获取患者信息
        CdrPatientMaster patient = cdrPatientMasterRepository.findByPatientId(patientId)
                .orElseThrow(() -> new BusinessException("患者不存在: " + patientId));

        // 3. 获取检验结果
        List<CdrLabResult> results = cdrLabResultRepository.findByReportId(report.getReportId());

        // 4. 分析每个检验项目
        List<LabItemAnalysisDTO> itemAnalyses = new ArrayList<>();
        Integer patientAge = calculateAge(patient.getBirthDate());
        for (CdrLabResult result : results) {
            LabItemAnalysisDTO analysis = analyzeItem(
                    result.getItemCode(),
                    result.getItemName(),
                    result.getResultValue(),
                    result.getResultUnit(),
                    patientAge,
                    patient.getGender()
            );
            itemAnalyses.add(analysis);
        }

        // 5. 趋势分析
        List<LabTrendAnalysisDTO> trendAnalyses = new ArrayList<>();
        if (Boolean.TRUE.equals(includeTrend)) {
            // 获取需要关注的项目进行趋势分析
            Set<String> itemsNeedingTrend = itemAnalyses.stream()
                    .filter(LabItemAnalysisDTO::getNeedAttention)
                    .map(LabItemAnalysisDTO::getItemCode)
                    .collect(Collectors.toSet());

            for (String itemCode : itemsNeedingTrend) {
                try {
                    LabTrendAnalysisDTO trend = analyzeTrend(patientId, itemCode, 12);
                    trendAnalyses.add(trend);
                } catch (Exception e) {
                    log.warn("趋势分析失败: itemCode={}, error={}", itemCode, e.getMessage());
                }
            }
        }

        // 6. 生成健康建议
        List<HealthAdviceDTO> healthAdvices = new ArrayList<>();
        if (Boolean.TRUE.equals(includeAdvice)) {
            healthAdvices = generateHealthAdvice(itemAnalyses, patientId);
        }

        // 7. 生成风险提示和建议
        List<String> riskWarnings = generateRiskWarnings(itemAnalyses);
        List<String> recommendedDepartments = generateRecommendedDepartments(itemAnalyses);
        List<String> recommendedRecheckItems = generateRecommendedRecheckItems(itemAnalyses);

        // 8. 判断总体评估
        String overallAssessment = determineOverallAssessment(itemAnalyses);

        // 9. 生成解读摘要
        String summary = generateSummary(itemAnalyses, overallAssessment);

        // 10. 判断是否需要立即就医
        Boolean needImmediateAttention = itemAnalyses.stream()
                .anyMatch(a -> "SEVERE".equals(a.getAbnormalSeverity()));

        // 11. 构建返回结果
        int normalCount = (int) itemAnalyses.stream().filter(a -> !a.getIsAbnormal()).count();
        int abnormalCount = (int) itemAnalyses.stream().filter(LabItemAnalysisDTO::getIsAbnormal).count();
        int criticalCount = (int) itemAnalyses.stream()
                .filter(a -> "SEVERE".equals(a.getAbnormalSeverity())).count();

        return LabInterpretationDTO.builder()
                .reportNo(reportNo)
                .reportId(report.getReportId())
                .patientId(patientId)
                .examType(report.getExamType())
                .examTypeName(getExamTypeName(report.getExamType()))
                .reportDate(report.getReportDate())
                .summary(summary)
                .overallAssessment(overallAssessment)
                .overallAssessmentDesc(getOverallAssessmentDesc(overallAssessment))
                .normalCount(normalCount)
                .abnormalCount(abnormalCount)
                .criticalCount(criticalCount)
                .itemAnalyses(itemAnalyses)
                .trendAnalyses(trendAnalyses)
                .healthAdvices(healthAdvices)
                .riskWarnings(riskWarnings)
                .recommendedDepartments(recommendedDepartments)
                .recommendedRecheckItems(recommendedRecheckItems)
                .needImmediateAttention(needImmediateAttention)
                .generatedAt(LocalDateTime.now())
                .version("1.0")
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LabInterpretationDTO> getPatientInterpretationSummary(String patientId, Integer months) {
        log.info("获取患者检验解读汇总: patientId={}, months={}", patientId, months);

        // 验证患者存在
        if (!cdrPatientMasterRepository.existsByPatientId(patientId)) {
            throw new BusinessException("患者不存在: " + patientId);
        }

        // 获取指定月数的检验报告
        int queryMonths = months != null ? months : 12;
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(queryMonths);

        List<CdrLabReport> reports = cdrLabReportRepository.findByPatientIdAndReportDateBetween(
                patientId, startDate, endDate);

        List<LabInterpretationDTO> interpretations = new ArrayList<>();
        for (CdrLabReport report : reports) {
            try {
                LabInterpretationDTO interpretation = interpretReport(
                        report.getReportNo(), patientId, false, false);
                interpretations.add(interpretation);
            } catch (Exception e) {
                log.warn("解读报告失败: reportNo={}, error={}", report.getReportNo(), e.getMessage());
            }
        }

        return interpretations;
    }

    @Override
    @Transactional(readOnly = true)
    public LabTrendAnalysisDTO analyzeTrend(String patientId, String itemCode, Integer months) {
        log.info("分析检验项目趋势: patientId={}, itemCode={}, months={}", patientId, itemCode, months);

        // 验证患者存在
        if (!cdrPatientMasterRepository.existsByPatientId(patientId)) {
            throw new BusinessException("患者不存在: " + patientId);
        }

        int queryMonths = months != null ? months : 12;
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(queryMonths);

        // 获取历史检验结果
        List<CdrLabResult> results = cdrLabResultRepository
                .findByPatientIdAndTestDateBetween(patientId, startDate, endDate);

        // 过滤指定项目
        List<CdrLabResult> filteredResults = results.stream()
                .filter(r -> itemCode.equalsIgnoreCase(r.getItemCode()))
                .sorted(Comparator.comparing(CdrLabResult::getTestDate))
                .collect(Collectors.toList());

        if (filteredResults.isEmpty()) {
            throw new BusinessException("未找到该项目的检验记录");
        }

        CdrLabResult latestResult = filteredResults.get(filteredResults.size() - 1);

        // 构建数据点
        List<LabTrendAnalysisDTO.TrendDataPoint> dataPoints = filteredResults.stream()
                .map(r -> LabTrendAnalysisDTO.TrendDataPoint.builder()
                        .reportNo(r.getReportId())
                        .testDate(r.getTestDate())
                        .resultValue(r.getResultValue())
                        .numericValue(parseNumericValue(r.getResultValue()))
                        .isAbnormal(isAbnormalResult(r))
                        .abnormalFlag(r.getAbnormalFlag())
                        .build())
                .collect(Collectors.toList());

        // 计算统计数据
        List<BigDecimal> numericValues = dataPoints.stream()
                .map(LabTrendAnalysisDTO.TrendDataPoint::getNumericValue)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        BigDecimal currentValue = parseNumericValue(latestResult.getResultValue());
        BigDecimal previousValue = filteredResults.size() > 1
                ? parseNumericValue(filteredResults.get(filteredResults.size() - 2).getResultValue())
                : null;
        LocalDate previousTestDate = filteredResults.size() > 1
                ? filteredResults.get(filteredResults.size() - 2).getTestDate()
                : null;

        // 计算变化
        String trendDirection = "STABLE";
        BigDecimal changePercent = null;
        String changeDescription = "无明显变化";

        if (previousValue != null && currentValue != null) {
            BigDecimal diff = currentValue.subtract(previousValue);
            changePercent = diff.divide(previousValue, 2, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));

            if (changePercent.compareTo(BigDecimal.valueOf(10)) > 0) {
                trendDirection = "UP";
                changeDescription = String.format("较上次上升%s%%", changePercent.setScale(1).toString());
            } else if (changePercent.compareTo(BigDecimal.valueOf(-10)) < 0) {
                trendDirection = "DOWN";
                changeDescription = String.format("较上次下降%s%%", changePercent.abs().setScale(1).toString());
            }
        }

        // 评估趋势
        String trendAssessment = "STABLE";
        if (numericValues.size() >= 3) {
            boolean improving = true;
            boolean worsening = true;
            for (int i = 1; i < numericValues.size(); i++) {
                if (numericValues.get(i).compareTo(numericValues.get(i - 1)) > 0) {
                    improving = false;
                }
                if (numericValues.get(i).compareTo(numericValues.get(i - 1)) < 0) {
                    worsening = false;
                }
            }
            if (improving) {
                trendAssessment = "WORSENING";
            } else if (worsening) {
                trendAssessment = "IMPROVING";
            }
        }

        BigDecimal historicalAvg = numericValues.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(numericValues.size()), 2, RoundingMode.HALF_UP);
        BigDecimal historicalMin = numericValues.stream().min(BigDecimal::compareTo).orElse(null);
        BigDecimal historicalMax = numericValues.stream().max(BigDecimal::compareTo).orElse(null);

        // 判断是否需要关注
        Boolean needAttention = dataPoints.stream()
                .anyMatch(dp -> Boolean.TRUE.equals(dp.getIsAbnormal()));

        return LabTrendAnalysisDTO.builder()
                .itemCode(itemCode)
                .itemName(latestResult.getItemName())
                .unit(latestResult.getResultUnit())
                .referenceRange(latestResult.getReferenceRange())
                .currentValue(latestResult.getResultValue())
                .numericCurrentValue(currentValue)
                .previousValue(previousValue != null ? previousValue.toString() : null)
                .numericPreviousValue(previousValue)
                .previousTestDate(previousTestDate)
                .historicalAverage(historicalAvg)
                .historicalMin(historicalMin)
                .historicalMax(historicalMax)
                .trendDirection(trendDirection)
                .trendDirectionDesc(getTrendDirectionDesc(trendDirection))
                .changePercent(changePercent)
                .changeDescription(changeDescription)
                .trendAssessment(trendAssessment)
                .trendAssessmentDesc(getTrendAssessmentDesc(trendAssessment))
                .needAttention(needAttention)
                .trendExplanation(generateTrendExplanation(trendDirection, trendAssessment, currentValue))
                .dataPointCount(numericValues.size())
                .analysisSpanMonths(queryMonths)
                .dataPoints(dataPoints)
                .build();
    }

    @Override
    public LabReferenceRangeDTO getItemReferenceRange(String itemCode) {
        return getItemReferenceRange(itemCode, null, null);
    }

    @Override
    public LabReferenceRangeDTO getItemReferenceRange(String itemCode, Integer age, String gender) {
        log.info("获取检验项目参考范围: itemCode={}, age={}, gender={}", itemCode, age, gender);

        LabItemReferenceConfig.ReferenceRange range =
                referenceConfig.getReferenceRange(itemCode, age, gender);
        LabItemReferenceConfig.ClinicalInfo clinicalInfo = referenceConfig.getClinicalInfo(itemCode);

        if (range == null) {
            throw new BusinessException("未找到项目参考范围: " + itemCode);
        }

        // 构建参考范围详情
        List<LabReferenceRangeDTO.ReferenceRangeDetail> details = new ArrayList<>();
        details.add(LabReferenceRangeDTO.ReferenceRangeDetail.builder()
                .populationType(range.getPopulationType())
                .populationDesc(getPopulationDesc(range.getPopulationType()))
                .ageMin(range.getAgeMin())
                .ageMax(range.getAgeMax())
                .gender(range.getGender())
                .referenceRange(range.getRangeText())
                .min(range.getMin())
                .max(range.getMax())
                .build());

        // 获取所有参考范围
        List<LabItemReferenceConfig.ReferenceRange> allRanges = referenceConfig.getReferenceRanges(itemCode);
        for (LabItemReferenceConfig.ReferenceRange r : allRanges) {
            if (r != range) {
                details.add(LabReferenceRangeDTO.ReferenceRangeDetail.builder()
                        .populationType(r.getPopulationType())
                        .populationDesc(getPopulationDesc(r.getPopulationType()))
                        .ageMin(r.getAgeMin())
                        .ageMax(r.getAgeMax())
                        .gender(r.getGender())
                        .referenceRange(r.getRangeText())
                        .min(r.getMin())
                        .max(r.getMax())
                        .build());
            }
        }

        return LabReferenceRangeDTO.builder()
                .itemCode(itemCode)
                .itemName(getItemName(itemCode))
                .category(getItemCategory(itemCode))
                .unit(getItemUnit(itemCode))
                .defaultReferenceRange(range.getRangeText())
                .defaultMin(range.getMin())
                .defaultMax(range.getMax())
                .referenceRanges(details)
                .clinicalSignificance(clinicalInfo != null ? clinicalInfo.getDescription() : null)
                .influencingFactors(clinicalInfo != null ? Collections.emptyList() : Collections.emptyList())
                .build();
    }

    @Override
    public LabInterpretationDTO interpretLabResults(LabReportInterpretRequest request) {
        log.info("解读检验结果: reportNo={}, patientId={}", request.getReportNo(), request.getPatientId());

        // 1. 获取患者信息
        CdrPatientMaster patient = cdrPatientMasterRepository.findByPatientId(request.getPatientId())
                .orElseThrow(() -> new BusinessException("患者不存在: " + request.getPatientId()));

        // 2. 如果提供了结果项，直接分析
        if (request.getResultItems() != null && !request.getResultItems().isEmpty()) {
            List<LabItemAnalysisDTO> itemAnalyses = new ArrayList<>();
            for (LabReportInterpretRequest.LabResultItemForInterpret item : request.getResultItems()) {
                LabItemAnalysisDTO analysis = analyzeItem(
                        item.getItemCode(),
                        item.getItemName(),
                        item.getResultValue(),
                        item.getUnit(),
                        request.getAge() != null ? request.getAge() : calculateAge(patient.getBirthDate()),
                        request.getGender() != null ? request.getGender() : patient.getGender()
                );
                itemAnalyses.add(analysis);
            }

            // 3. 生成健康建议
            List<HealthAdviceDTO> healthAdvices = new ArrayList<>();
            if (Boolean.TRUE.equals(request.getGenerateHealthAdvice())) {
                healthAdvices = generateHealthAdvice(itemAnalyses, request.getPatientId());
            }

            // 4. 构建返回结果
            int normalCount = (int) itemAnalyses.stream().filter(a -> !a.getIsAbnormal()).count();
            int abnormalCount = (int) itemAnalyses.stream().filter(LabItemAnalysisDTO::getIsAbnormal).count();

            return LabInterpretationDTO.builder()
                    .reportNo(request.getReportNo())
                    .patientId(request.getPatientId())
                    .summary(generateSummary(itemAnalyses, "PENDING"))
                    .overallAssessment(determineOverallAssessment(itemAnalyses))
                    .overallAssessmentDesc(getOverallAssessmentDesc(determineOverallAssessment(itemAnalyses)))
                    .normalCount(normalCount)
                    .abnormalCount(abnormalCount)
                    .itemAnalyses(itemAnalyses)
                    .healthAdvices(healthAdvices)
                    .generatedAt(LocalDateTime.now())
                    .version("1.0")
                    .build();
        }

        // 5. 如果没有提供结果项，根据报告号查找报告进行解读
        return interpretReport(request.getReportNo(), request.getPatientId(),
                request.getIncludeTrendAnalysis(), request.getGenerateHealthAdvice());
    }

    @Override
    public LabItemAnalysisDTO analyzeItem(String itemCode, String itemName, String resultValue,
                                         String unit, Integer age, String gender) {
        log.debug("分析检验项目: itemCode={}, resultValue={}, age={}, gender={}",
                itemCode, resultValue, age, gender);

        BigDecimal numericValue = parseNumericValue(resultValue);
        String abnormalFlag = evaluateAbnormal(itemCode, resultValue, age, gender);

        LabItemReferenceConfig.ReferenceRange range =
                referenceConfig.getReferenceRange(itemCode, age, gender);
        LabItemReferenceConfig.ClinicalInfo clinicalInfo =
                referenceConfig.getClinicalInfo(itemCode);

        // 计算异常程度
        String abnormalSeverity = "NONE";
        String abnormalSeverityDesc = "正常";
        BigDecimal deviationPercent = null;

        if (!"N".equals(abnormalFlag) && range != null && numericValue != null) {
            deviationPercent = calculateDeviationPercent(numericValue, range.getMin(), range.getMax());
            abnormalSeverity = determineAbnormalSeverity(abnormalFlag, deviationPercent);
            abnormalSeverityDesc = getAbnormalSeverityDesc(abnormalSeverity);
        }

        // 获取临床意义
        String clinicalSignificance = null;
        List<String> possibleCauses = Collections.emptyList();
        String recommendation = null;
        List<String> relatedDiseases = Collections.emptyList();

        if (clinicalInfo != null && !"N".equals(abnormalFlag)) {
            clinicalSignificance = clinicalInfo.getDescription();
            possibleCauses = clinicalInfo.getAbnormalMeanings();
            relatedDiseases = clinicalInfo.getRecommendedDepartments();
        }

        // 判断是否需要关注和优先级
        boolean needAttention = !"N".equals(abnormalFlag);
        String priority = determinePriority(abnormalSeverity, itemCode);

        return LabItemAnalysisDTO.builder()
                .itemCode(itemCode)
                .itemName(itemName != null ? itemName : getItemName(itemCode))
                .category(getItemCategory(itemCode))
                .categoryName(getCategoryName(getItemCategory(itemCode)))
                .resultValue(resultValue)
                .numericValue(numericValue)
                .unit(unit != null ? unit : getItemUnit(itemCode))
                .referenceRange(range != null ? range.getRangeText() : null)
                .referenceMin(range != null ? range.getMin() : null)
                .referenceMax(range != null ? range.getMax() : null)
                .isAbnormal(needAttention)
                .abnormalFlag(abnormalFlag)
                .abnormalSeverity(abnormalSeverity)
                .abnormalSeverityDesc(abnormalSeverityDesc)
                .deviationPercent(deviationPercent)
                .clinicalSignificance(clinicalSignificance)
                .possibleCauses(possibleCauses)
                .recommendation(recommendation)
                .relatedDiseases(relatedDiseases)
                .needAttention(needAttention)
                .priority(priority)
                .build();
    }

    @Override
    public List<HealthAdviceDTO> generateHealthAdvice(List<LabItemAnalysisDTO> itemAnalyses,
                                                      String patientId) {
        log.info("生成健康建议: patientId={}, itemCount={}", patientId, itemAnalyses.size());

        List<HealthAdviceDTO> advices = new ArrayList<>();
        long adviceId = 1L;

        for (LabItemAnalysisDTO analysis : itemAnalyses) {
            if (!analysis.getIsAbnormal()) {
                continue;
            }

            // 根据项目编码和异常类型生成建议
            String conditionCode = determineConditionCode(analysis);

            List<LabItemReferenceConfig.AdviceRule> rules =
                    referenceConfig.getAdviceRules(conditionCode);

            for (LabItemReferenceConfig.AdviceRule rule : rules) {
                advices.add(HealthAdviceDTO.builder()
                        .adviceId(adviceId++)
                        .adviceType(rule.getType())
                        .adviceTypeDesc(getAdviceTypeDesc(rule.getType()))
                        .title(rule.getTitle())
                        .content(rule.getContent())
                        .detailedDescription(generateDetailedAdvice(rule, analysis))
                        .priority(rule.getPriority())
                        .priorityDesc(getPriorityDesc(rule.getPriority()))
                        .relatedItemCode(analysis.getItemCode())
                        .relatedItemName(analysis.getItemName())
                        .source("RULE")
                        .immediate("HIGH".equals(rule.getPriority()))
                        .timeframe(getTimeframeByPriority(rule.getPriority()))
                        .actionItems(generateActionItems(rule))
                        .build());
            }
        }

        return advices;
    }

    @Override
    public String evaluateAbnormal(String itemCode, String resultValue, Integer age, String gender) {
        BigDecimal value = parseNumericValue(resultValue);
        if (value == null) {
            return "N";
        }

        LabItemReferenceConfig.ReferenceRange range =
                referenceConfig.getReferenceRange(itemCode, age, gender);

        if (range == null) {
            return "N";
        }

        // 检查危急值
        if (referenceConfig.isCriticalValue(itemCode, value)) {
            if (value.compareTo(range.getMin()) < 0) {
                return "LL";
            } else {
                return "HH";
            }
        }

        // 判断异常
        if (value.compareTo(range.getMax()) > 0) {
            BigDecimal threshold = range.getMax().multiply(BigDecimal.valueOf(1.5));
            if (value.compareTo(threshold) > 0) {
                return "HH";
            }
            return "H";
        }

        if (value.compareTo(range.getMin()) < 0) {
            BigDecimal threshold = range.getMin().multiply(BigDecimal.valueOf(0.5));
            if (value.compareTo(threshold) < 0) {
                return "LL";
            }
            return "L";
        }

        return "N";
    }

    @Override
    public String getClinicalSignificance(String itemCode) {
        LabItemReferenceConfig.ClinicalInfo info = referenceConfig.getClinicalInfo(itemCode);
        return info != null ? info.getDescription() : null;
    }

    @Override
    public List<LabInterpretationDTO> batchInterpretReports(List<String> reportNos) {
        log.info("批量解读检验报告: count={}", reportNos.size());

        List<LabInterpretationDTO> results = new ArrayList<>();
        for (String reportNo : reportNos) {
            try {
                LabInterpretationDTO interpretation = interpretReport(reportNo);
                results.add(interpretation);
            } catch (Exception e) {
                log.warn("解读报告失败: reportNo={}, error={}", reportNo, e.getMessage());
            }
        }

        return results;
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 解析数值
     */
    private BigDecimal parseNumericValue(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            String cleaned = value.replaceAll("[^0-9.-]", "");
            if (cleaned.isEmpty()) {
                return null;
            }
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 计算年龄
     */
    private Integer calculateAge(LocalDate birthDate) {
        if (birthDate == null) {
            return null;
        }
        return LocalDate.now().getYear() - birthDate.getYear();
    }

    /**
     * 判断结果是否异常
     */
    private boolean isAbnormalResult(CdrLabResult result) {
        return result.getAbnormalFlag() != null &&
                !"N".equals(result.getAbnormalFlag()) &&
                !result.getAbnormalFlag().isEmpty();
    }

    /**
     * 计算偏离百分比
     */
    private BigDecimal calculateDeviationPercent(BigDecimal value, BigDecimal min, BigDecimal max) {
        if (min == null || max == null || value == null) {
            return null;
        }

        BigDecimal mid = min.add(max).divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        BigDecimal range = max.subtract(min);

        if (range.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        if (value.compareTo(min) < 0) {
            return value.subtract(min).divide(range, 2, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
        } else if (value.compareTo(max) > 0) {
            return value.subtract(max).divide(range, 2, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
        }

        return BigDecimal.ZERO;
    }

    /**
     * 判断异常严重程度
     */
    private String determineAbnormalSeverity(String abnormalFlag, BigDecimal deviationPercent) {
        if ("HH".equals(abnormalFlag) || "LL".equals(abnormalFlag)) {
            return "SEVERE";
        }

        if (deviationPercent == null) {
            return "MILD";
        }

        if (deviationPercent.abs().compareTo(BigDecimal.valueOf(50)) > 0) {
            return "SEVERE";
        } else if (deviationPercent.abs().compareTo(BigDecimal.valueOf(20)) > 0) {
            return "MODERATE";
        }

        return "MILD";
    }

    /**
     * 确定总体评估
     */
    private String determineOverallAssessment(List<LabItemAnalysisDTO> itemAnalyses) {
        boolean hasCritical = itemAnalyses.stream()
                .anyMatch(a -> "SEVERE".equals(a.getAbnormalSeverity()));
        boolean hasAbnormal = itemAnalyses.stream()
                .anyMatch(LabItemAnalysisDTO::getIsAbnormal);

        if (hasCritical) {
            return "CRITICAL";
        } else if (hasAbnormal) {
            return "ABNORMAL";
        }

        return "NORMAL";
    }

    /**
     * 生成摘要
     */
    private String generateSummary(List<LabItemAnalysisDTO> itemAnalyses, String overallAssessment) {
        long abnormalCount = itemAnalyses.stream().filter(LabItemAnalysisDTO::getIsAbnormal).count();

        if (abnormalCount == 0) {
            return "本次检验结果未见明显异常，各项指标均在正常范围内。建议继续保持健康的生活方式，定期体检。";
        }

        List<LabItemAnalysisDTO> abnormalItems = itemAnalyses.stream()
                .filter(LabItemAnalysisDTO::getIsAbnormal)
                .toList();

        StringBuilder summary = new StringBuilder();
        summary.append("本次检验共发现").append(abnormalCount).append("项异常。");

        List<String> severeItems = abnormalItems.stream()
                .filter(a -> "SEVERE".equals(a.getAbnormalSeverity()))
                .map(LabItemAnalysisDTO::getItemName)
                .toList();

        if (!severeItems.isEmpty()) {
            summary.append("其中").append(String.join("、", severeItems))
                    .append("存在显著异常，需要重点关注。");
        }

        return summary.toString();
    }

    /**
     * 生成风险提示
     */
    private List<String> generateRiskWarnings(List<LabItemAnalysisDTO> itemAnalyses) {
        List<String> warnings = new ArrayList<>();

        for (LabItemAnalysisDTO analysis : itemAnalyses) {
            if ("SEVERE".equals(analysis.getAbnormalSeverity())) {
                warnings.add(analysis.getItemName() + "存在显著异常，建议尽快就医检查");
            }
        }

        // 检查组合风险
        boolean hasHypertensionRisk = itemAnalyses.stream()
                .anyMatch(a -> "BP".equals(a.getItemCode()) || "BP_HIGH".equals(a.getItemCode()));
        boolean hasDiabetesRisk = itemAnalyses.stream()
                .anyMatch(a -> "GLU".equals(a.getItemCode()) && a.getIsAbnormal());
        boolean hasLipidRisk = itemAnalyses.stream()
                .anyMatch(a -> ("TC".equals(a.getItemCode()) || "TG".equals(a.getItemCode()))
                        && a.getIsAbnormal());

        if (hasHypertensionRisk && hasDiabetesRisk && hasLipidRisk) {
            warnings.add("存在代谢综合征风险，建议心内科或内分泌科综合评估");
        }

        return warnings;
    }

    /**
     * 生成建议就诊科室
     */
    private List<String> generateRecommendedDepartments(List<LabItemAnalysisDTO> itemAnalyses) {
        Set<String> departments = new TreeSet<>();

        for (LabItemAnalysisDTO analysis : itemAnalyses) {
            if (analysis.getRelatedDiseases() != null) {
                departments.addAll(analysis.getRelatedDiseases());
            }
        }

        return new ArrayList<>(departments);
    }

    /**
     * 生成建议复查项目
     */
    private List<String> generateRecommendedRecheckItems(List<LabItemAnalysisDTO> itemAnalyses) {
        return itemAnalyses.stream()
                .filter(a -> a.getIsAbnormal() && !"SEVERE".equals(a.getAbnormalSeverity()))
                .map(LabItemAnalysisDTO::getItemName)
                .toList();
    }

    /**
     * 确定建议条件编码
     */
    private String determineConditionCode(LabItemAnalysisDTO analysis) {
        String itemCode = analysis.getItemCode().toUpperCase();
        String abnormalFlag = analysis.getAbnormalFlag();

        if ("H".equals(abnormalFlag) || "HH".equals(abnormalFlag)) {
            return switch (itemCode) {
                case "GLU", "HBA1C" -> "GLU_HIGH";
                case "TC", "TG", "LDL_C" -> "LIPID_HIGH";
                case "UA" -> "UA_HIGH";
                case "ALT", "AST", "GGT" -> "LIVER_HIGH";
                default -> itemCode + "_HIGH";
            };
        }

        if ("L".equals(abnormalFlag) || "LL".equals(abnormalFlag)) {
            if ("HGB".equals(itemCode) || "RBC".equals(itemCode)) {
                return "ANEMIA";
            }
        }

        return itemCode;
    }

    /**
     * 生成详细建议
     */
    private String generateDetailedAdvice(LabItemReferenceConfig.AdviceRule rule,
                                         LabItemAnalysisDTO analysis) {
        StringBuilder detail = new StringBuilder();
        detail.append(rule.getContent());

        if (analysis.getDeviationPercent() != null) {
            detail.append(" (当前值偏离正常范围约")
                    .append(analysis.getDeviationPercent().abs().setScale(0).toString())
                    .append("%)");
        }

        return detail.toString();
    }

    /**
     * 生成行动项
     */
    private List<String> generateActionItems(LabItemReferenceConfig.AdviceRule rule) {
        List<String> items = new ArrayList<>();
        String[] parts = rule.getContent().split("，|。");
        for (String part : parts) {
            if (!part.isEmpty()) {
                items.add(part.trim());
            }
        }
        return items.isEmpty() ? Collections.singletonList(rule.getContent()) : items;
    }

    /**
     * 生成趋势说明
     */
    private String generateTrendExplanation(String trendDirection, String trendAssessment,
                                           BigDecimal currentValue) {
        if ("IMPROVING".equals(trendAssessment)) {
            return "指标呈改善趋势，继续当前治疗方案";
        } else if ("WORSENING".equals(trendAssessment)) {
            return "指标呈恶化趋势，建议咨询医生调整治疗方案";
        }
        return "指标基本稳定，继续监测";
    }

    // ==================== Getter辅助方法 ====================

    private String getExamTypeName(String examType) {
        if (examType == null) return null;
        return switch (examType) {
            case "BLOOD_ROUTINE" -> "血常规";
            case "BIOCHEMISTRY" -> "生化检验";
            case "IMMUNOLOGY" -> "免疫检验";
            case "URINE_ROUTINE" -> "尿常规";
            case "COAGULATION" -> "凝血功能";
            case "LIPID" -> "血脂";
            case "LIVER_FUNCTION" -> "肝功能";
            case "KIDNEY_FUNCTION" -> "肾功能";
            case "THYROID" -> "甲状腺功能";
            default -> examType;
        };
    }

    private String getOverallAssessmentDesc(String assessment) {
        return switch (assessment) {
            case "NORMAL" -> "正常";
            case "ABNORMAL" -> "异常";
            case "CRITICAL" -> "危急";
            default -> "未知";
        };
    }

    private String getTrendDirectionDesc(String direction) {
        return switch (direction) {
            case "UP" -> "上升";
            case "DOWN" -> "下降";
            case "STABLE" -> "稳定";
            case "FLUCTUATING" -> "波动";
            default -> "未知";
        };
    }

    private String getTrendAssessmentDesc(String assessment) {
        return switch (assessment) {
            case "IMPROVING" -> "改善";
            case "WORSENING" -> "恶化";
            case "STABLE" -> "稳定";
            default -> "未知";
        };
    }

    private String getAbnormalSeverityDesc(String severity) {
        return switch (severity) {
            case "MILD" -> "轻度异常";
            case "MODERATE" -> "中度异常";
            case "SEVERE" -> "重度异常";
            default -> "正常";
        };
    }

    private String getAdviceTypeDesc(String type) {
        return switch (type) {
            case "DIET" -> "饮食建议";
            case "EXERCISE" -> "运动建议";
            case "LIFESTYLE" -> "生活方式";
            case "MEDICAL" -> "医疗建议";
            case "RECHECK" -> "复查建议";
            case "SPECIALIST" -> "专科就诊";
            default -> type;
        };
    }

    private String getPriorityDesc(String priority) {
        return switch (priority) {
            case "HIGH" -> "高";
            case "MEDIUM" -> "中";
            case "LOW" -> "低";
            default -> priority;
        };
    }

    private String getTimeframeByPriority(String priority) {
        return switch (priority) {
            case "HIGH" -> "立即";
            case "MEDIUM" -> "一周内";
            case "LOW" -> "一个月内";
            default -> "尽快";
        };
    }

    private String getPopulationDesc(String populationType) {
        return switch (populationType) {
            case "ALL" -> "通用";
            case "ADULT" -> "成年人";
            case "ADULT_MALE" -> "成年男性";
            case "ADULT_FEMALE" -> "成年女性";
            case "CHILD" -> "儿童";
            case "ELDERLY" -> "老年人";
            case "PREGNANT" -> "孕妇";
            default -> populationType;
        };
    }

    private String getItemName(String itemCode) {
        Map<String, String> names = Map.ofEntries(
                Map.entry("WBC", "白细胞计数"),
                Map.entry("RBC", "红细胞计数"),
                Map.entry("HGB", "血红蛋白"),
                Map.entry("PLT", "血小板计数"),
                Map.entry("GLU", "葡萄糖"),
                Map.entry("HBA1C", "糖化血红蛋白"),
                Map.entry("ALT", "丙氨酸转氨酶"),
                Map.entry("AST", "天门冬氨酸转氨酶"),
                Map.entry("TC", "总胆固醇"),
                Map.entry("TG", "甘油三酯"),
                Map.entry("UA", "尿酸"),
                Map.entry("CRE", "肌酐"),
                Map.entry("TSH", "促甲状腺激素")
        );
        return names.getOrDefault(itemCode.toUpperCase(), itemCode);
    }

    private String getItemCategory(String itemCode) {
        String code = itemCode.toUpperCase();
        if (code.matches("WBC|RBC|HGB|HCT|PLT|MCV|MCH|MCHC")) {
            return "BLOOD_ROUTINE";
        }
        if (code.matches("ALT|AST|GGT|ALP|TBIL|DBIL|ALB|GLB")) {
            return "LIVER_FUNCTION";
        }
        if (code.matches("TC|TG|HDL|LDL")) {
            return "LIPID";
        }
        if (code.matches("CRE|BUN|UA")) {
            return "KIDNEY_FUNCTION";
        }
        if (code.matches("GLU|HBA1C")) {
            return "METABOLIC";
        }
        if (code.matches("TSH|FT3|FT4|TT3|TT4")) {
            return "THYROID";
        }
        if (code.matches("PT|APTT|TT|FIB")) {
            return "COAGULATION";
        }
        return "OTHER";
    }

    private String getCategoryName(String category) {
        return switch (category) {
            case "BLOOD_ROUTINE" -> "血常规";
            case "LIVER_FUNCTION" -> "肝功能";
            case "LIPID" -> "血脂";
            case "KIDNEY_FUNCTION" -> "肾功能";
            case "METABOLIC" -> "代谢指标";
            case "THYROID" -> "甲状腺功能";
            case "COAGULATION" -> "凝血功能";
            default -> "其他";
        };
    }

    private String getItemUnit(String itemCode) {
        Map<String, String> units = Map.ofEntries(
                Map.entry("WBC", "10^9/L"),
                Map.entry("RBC", "10^12/L"),
                Map.entry("HGB", "g/L"),
                Map.entry("PLT", "10^9/L"),
                Map.entry("GLU", "mmol/L"),
                Map.entry("HBA1C", "%"),
                Map.entry("ALT", "U/L"),
                Map.entry("AST", "U/L"),
                Map.entry("TC", "mmol/L"),
                Map.entry("TG", "mmol/L"),
                Map.entry("UA", "umol/L"),
                Map.entry("CRE", "umol/L"),
                Map.entry("TSH", "mIU/L")
        );
        return units.getOrDefault(itemCode.toUpperCase(), "");
    }

    private String determinePriority(String abnormalSeverity, String itemCode) {
        if ("SEVERE".equals(abnormalSeverity)) {
            return "HIGH";
        }
        if ("MODERATE".equals(abnormalSeverity)) {
            return "MEDIUM";
        }
        // 特殊项目即使轻度异常也需要关注
        if (Arrays.asList("GLU", "CRE", "HGB", "PLT").contains(itemCode.toUpperCase())) {
            return "MEDIUM";
        }
        return "LOW";
    }
}
