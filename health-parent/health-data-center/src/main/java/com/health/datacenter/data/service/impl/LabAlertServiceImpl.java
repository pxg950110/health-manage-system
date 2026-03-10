package com.health.datacenter.data.service.impl;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.CdrLabReportSyncDTO;
import com.health.datacenter.data.dto.LabAlertDTO;
import com.health.datacenter.data.dto.LabAlertRuleDTO;
import com.health.datacenter.data.dto.LabTrendDataDTO;
import com.health.datacenter.data.entity.*;
import com.health.datacenter.data.repository.*;
import com.health.datacenter.data.service.CdrLabSyncService;
import com.health.datacenter.data.service.LabAlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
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
 * 检验预警服务实现类
 * 提供检验危急值预警、异常趋势分析、预警规则管理等功能
 */
@Slf4j
@Service
public class LabAlertServiceImpl implements LabAlertService {

    private final LabAlertRuleRepository labAlertRuleRepository;
    private final AnomalyAlertRepository anomalyAlertRepository;
    private final CdrLabResultRepository cdrLabResultRepository;
    private final CdrPatientMasterRepository cdrPatientMasterRepository;
    private final CdrHealthProfileLinkRepository cdrHealthProfileLinkRepository;
    private final CdrLabSyncService cdrLabSyncService;

    public LabAlertServiceImpl(
            LabAlertRuleRepository labAlertRuleRepository,
            AnomalyAlertRepository anomalyAlertRepository,
            CdrLabResultRepository cdrLabResultRepository,
            CdrPatientMasterRepository cdrPatientMasterRepository,
            CdrHealthProfileLinkRepository cdrHealthProfileLinkRepository,
            @Lazy CdrLabSyncService cdrLabSyncService) {
        this.labAlertRuleRepository = labAlertRuleRepository;
        this.anomalyAlertRepository = anomalyAlertRepository;
        this.cdrLabResultRepository = cdrLabResultRepository;
        this.cdrPatientMasterRepository = cdrPatientMasterRepository;
        this.cdrHealthProfileLinkRepository = cdrHealthProfileLinkRepository;
        this.cdrLabSyncService = cdrLabSyncService;
    }

    private static final DateTimeFormatter ID_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final int TREND_ANALYSIS_MONTHS = 6;

    @Override
    @Transactional
    public List<LabAlertDTO> checkAndCreateAlerts(Object report, List<?> results, Object patient) {
        log.info("开始检查检验预警");

        List<LabAlertDTO> alerts = new ArrayList<>();

        if (!(report instanceof com.health.datacenter.data.entity.CdrLabReport labReport)) {
            log.warn("报告类型不匹配，跳过预警检查");
            return alerts;
        }

        @SuppressWarnings("unchecked")
        List<com.health.datacenter.data.entity.CdrLabResult> labResults = (List<com.health.datacenter.data.entity.CdrLabResult>) results;

        if (!(patient instanceof CdrPatientMaster patientMaster)) {
            log.warn("患者类型不匹配，跳过预警检查");
            return alerts;
        }

        // 获取关联的健康档案ID
        Long userId = getHealthProfileId(patientMaster.getPatientId());

        // 检查每个结果项
        for (com.health.datacenter.data.entity.CdrLabResult result : labResults) {
            // 检查危急值预警
            LabAlertDTO criticalAlert = checkCriticalValue(labReport, result, userId);
            if (criticalAlert != null) {
                LabAlertDTO saved = saveAlert(criticalAlert);
                alerts.add(saved);
            }

            // 检查异常值预警
            LabAlertDTO abnormalAlert = checkAbnormalValue(labReport, result, userId);
            if (abnormalAlert != null) {
                LabAlertDTO saved = saveAlert(abnormalAlert);
                alerts.add(saved);
            }

            // 检查趋势预警
            LabAlertDTO trendAlert = checkTrendForResult(labReport, result, userId);
            if (trendAlert != null) {
                LabAlertDTO saved = saveAlert(trendAlert);
                alerts.add(saved);
            }
        }

        log.info("检验预警检查完成，触发预警数: {}", alerts.size());
        return alerts;
    }

    @Override
    public LabAlertDTO checkValueAlert(String patientId, String itemCode, String value, String unit) {
        log.debug("检查值预警: patientId={}, itemCode={}, value={}", patientId, itemCode, value);

        // 获取项目的预警规则
        List<LabAlertRule> rules = labAlertRuleRepository.findByItemCodeAndEnabledTrue(itemCode);

        if (rules.isEmpty()) {
            return null;
        }

        // 尝试解析数值
        BigDecimal numericValue = parseNumericValue(value);
        if (numericValue == null) {
            return null;
        }

        // 检查是否符合规则
        for (LabAlertRule rule : rules) {
            if (rule.getRuleType().equals("CRITICAL") || rule.getRuleType().equals("ABNORMAL")) {
                if (rule.getMaxThreshold() != null && numericValue.compareTo(rule.getMaxThreshold()) > 0) {
                    return buildAlertFromRule(rule, patientId, itemCode, value, "HIGH",
                            "检测到高值: " + value + (unit != null ? " " + unit : "") +
                                    "，超过阈值 " + rule.getMaxThreshold());
                }
                if (rule.getMinThreshold() != null && numericValue.compareTo(rule.getMinThreshold()) < 0) {
                    return buildAlertFromRule(rule, patientId, itemCode, value, "LOW",
                            "检测到低值: " + value + (unit != null ? " " + unit : "") +
                                    "，低于阈值 " + rule.getMinThreshold());
                }
            }
        }

        return null;
    }

    @Override
    public LabAlertDTO checkTrendAlert(String patientId, String itemCode) {
        log.debug("检查趋势预警: patientId={}, itemCode={}", patientId, itemCode);

        // 获取趋势数据
        LabTrendDataDTO trend = cdrLabSyncService.getLabResultTrend(patientId, itemCode, TREND_ANALYSIS_MONTHS);

        if (trend.getDataPoints() == null || trend.getDataPoints().size() < 3) {
            return null;
        }

        // 检查连续异常
        List<LabTrendDataDTO.TrendDataPoint> points = trend.getDataPoints();
        int consecutiveAbnormal = 0;
        for (LabTrendDataDTO.TrendDataPoint point : points) {
            if (Boolean.TRUE.equals(point.getIsAbnormal())) {
                consecutiveAbnormal++;
            }
        }

        // 查找趋势预警规则
        List<LabAlertRule> rules = labAlertRuleRepository
                .findByItemCodeAndRuleTypeAndEnabledTrue(itemCode, "TREND");

        for (LabAlertRule rule : rules) {
            if (rule.getConsecutiveCount() != null && consecutiveAbnormal >= rule.getConsecutiveCount()) {
                return buildAlertFromRule(rule, patientId, itemCode,
                        points.get(points.size() - 1).getResultValue(), "TREND",
                        "连续" + consecutiveAbnormal + "次检验结果异常");
            }
        }

        return null;
    }

    @Override
    public LabAlertDTO checkDeltaAlert(String patientId, String itemCode, String currentValue) {
        log.debug("检查变化预警: patientId={}, itemCode={}, currentValue={}", patientId, itemCode, currentValue);

        // 获取趋势数据
        LabTrendDataDTO trend = cdrLabSyncService.getLabResultTrend(patientId, itemCode, TREND_ANALYSIS_MONTHS);

        if (trend.getDataPoints() == null || trend.getDataPoints().size() < 2) {
            return null;
        }

        List<LabTrendDataDTO.TrendDataPoint> points = trend.getDataPoints();
        BigDecimal current = parseNumericValue(currentValue);
        BigDecimal previous = points.get(points.size() - 2).getNumericValue();

        if (current == null || previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }

        // 计算变化百分比
        BigDecimal changePercent = current.subtract(previous)
                .divide(previous, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        // 查找变化预警规则
        List<LabAlertRule> rules = labAlertRuleRepository
                .findByItemCodeAndRuleTypeAndEnabledTrue(itemCode, "DELTA");

        for (LabAlertRule rule : rules) {
            if (rule.getDeltaThreshold() != null &&
                    changePercent.abs().compareTo(rule.getDeltaThreshold()) > 0) {
                String direction = changePercent.compareTo(BigDecimal.ZERO) > 0 ? "上升" : "下降";
                return buildAlertFromRule(rule, patientId, itemCode, currentValue, "DELTA",
                        "检验结果" + direction + " " + changePercent.abs().setScale(1, RoundingMode.HALF_UP) + "%");
            }
        }

        return null;
    }

    @Override
    @Transactional
    public LabAlertRuleDTO createAlertRule(LabAlertRuleDTO ruleDTO) {
        log.info("创建预警规则: itemCode={}, ruleType={}, ruleName={}",
                ruleDTO.getItemCode(), ruleDTO.getRuleType(), ruleDTO.getRuleName());

        // 检查是否已存在相同项目的同类规则
        List<LabAlertRule> existingRules = labAlertRuleRepository
                .findByItemCodeAndRuleTypeAndEnabledTrue(ruleDTO.getItemCode(), ruleDTO.getRuleType());

        for (LabAlertRule existing : existingRules) {
            if (existing.getRuleName().equals(ruleDTO.getRuleName())) {
                throw new BusinessException("同名规则已存在: " + ruleDTO.getRuleName());
            }
        }

        LabAlertRule entity = convertRuleToEntity(ruleDTO);
        LabAlertRule saved = labAlertRuleRepository.save(entity);

        log.info("预警规则创建成功: id={}", saved.getId());
        return convertRuleToDTO(saved);
    }

    @Override
    @Transactional
    public LabAlertRuleDTO updateAlertRule(Long ruleId, LabAlertRuleDTO ruleDTO) {
        log.info("更新预警规则: id={}", ruleId);

        LabAlertRule rule = labAlertRuleRepository.findById(ruleId)
                .orElseThrow(() -> new BusinessException("预警规则不存在: " + ruleId));

        BeanUtils.copyProperties(ruleDTO, rule, "id", "createdAt");

        LabAlertRule saved = labAlertRuleRepository.save(rule);

        log.info("预警规则更新成功: id={}", ruleId);
        return convertRuleToDTO(saved);
    }

    @Override
    @Transactional
    public void deleteAlertRule(Long ruleId) {
        log.info("删除预警规则: id={}", ruleId);

        if (!labAlertRuleRepository.existsById(ruleId)) {
            throw new BusinessException("预警规则不存在: " + ruleId);
        }

        labAlertRuleRepository.deleteById(ruleId);
        log.info("预警规则删除成功: id={}", ruleId);
    }

    @Override
    public List<LabAlertRuleDTO> getItemAlertRules(String itemCode) {
        log.debug("查询项目预警规则: itemCode={}", itemCode);

        List<LabAlertRule> rules = labAlertRuleRepository.findByItemCodeAndEnabledTrue(itemCode);
        return rules.stream()
                .map(this::convertRuleToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<LabAlertRuleDTO> getAllEnabledRules() {
        log.debug("查询所有启用的预警规则");

        List<LabAlertRule> rules = labAlertRuleRepository.findByEnabledTrueOrderByPriorityDesc();
        return rules.stream()
                .map(this::convertRuleToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<LabAlertDTO> getPatientAlerts(String patientId, Boolean unreadOnly) {
        log.info("查询患者预警: patientId={}, unreadOnly={}", patientId, unreadOnly);

        // 获取健康档案ID
        Long userId = getHealthProfileId(patientId);

        List<AnomalyAlert> alerts;
        if (Boolean.TRUE.equals(unreadOnly)) {
            alerts = anomalyAlertRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
        } else {
            alerts = anomalyAlertRepository.findByUserIdOrderByCreatedAtDesc(userId);
        }

        return alerts.stream()
                .filter(a -> "LAB".equals(a.getDataType()))
                .map(this::convertAnomalyAlertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void markAlertAsRead(Long alertId) {
        log.info("标记预警为已读: alertId={}", alertId);

        AnomalyAlert alert = anomalyAlertRepository.findById(alertId)
                .orElseThrow(() -> new BusinessException("预警记录不存在: " + alertId));

        alert.setIsRead(true);
        anomalyAlertRepository.save(alert);
    }

    @Override
    @Transactional
    public void resolveAlert(Long alertId, String note) {
        log.info("处理预警: alertId={}, note={}", alertId, note);

        AnomalyAlert alert = anomalyAlertRepository.findById(alertId)
                .orElseThrow(() -> new BusinessException("预警记录不存在: " + alertId));

        alert.setIsResolved(true);
        alert.setResolvedAt(LocalDateTime.now());
        anomalyAlertRepository.save(alert);
    }

    @Override
    public List<LabAlertDTO> batchCheckAlerts(List<CdrLabReportSyncDTO> requests) {
        log.info("批量检查检验预警: reportCount={}", requests.size());

        List<LabAlertDTO> allAlerts = new ArrayList<>();

        for (CdrLabReportSyncDTO request : requests) {
            if (Boolean.TRUE.equals(request.getTriggerAlert()) && request.getResults() != null) {
                for (var result : request.getResults()) {
                    LabAlertDTO alert = checkValueAlert(
                            request.getPatientId(),
                            result.getItemCode(),
                            result.getResultValue(),
                            result.getResultUnit()
                    );
                    if (alert != null) {
                        allAlerts.add(alert);
                    }
                }
            }
        }

        return allAlerts;
    }

    @Override
    public String evaluateReferenceRange(String value, String referenceRange) {
        if (value == null || referenceRange == null) {
            return "N";
        }

        BigDecimal numericValue = parseNumericValue(value);
        if (numericValue == null) {
            return "N";
        }

        // 解析参考范围
        String[] parts = referenceRange.split("-");
        if (parts.length == 2) {
            BigDecimal min = parseNumericValue(parts[0].trim());
            BigDecimal max = parseNumericValue(parts[1].trim());

            if (min != null && max != null) {
                if (numericValue.compareTo(max) > 0) {
                    return "H";
                } else if (numericValue.compareTo(min) < 0) {
                    return "L";
                }
            }
        }

        return "N";
    }

    @Override
    public boolean isCriticalValue(String itemCode, String value) {
        BigDecimal numericValue = parseNumericValue(value);
        if (numericValue == null) {
            return false;
        }

        List<LabAlertRule> rules = labAlertRuleRepository
                .findByItemCodeAndRuleTypeAndEnabledTrue(itemCode, "CRITICAL");

        for (LabAlertRule rule : rules) {
            if ((rule.getMaxThreshold() != null && numericValue.compareTo(rule.getMaxThreshold()) > 0) ||
                    (rule.getMinThreshold() != null && numericValue.compareTo(rule.getMinThreshold()) < 0)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 检查危急值
     */
    private LabAlertDTO checkCriticalValue(com.health.datacenter.data.entity.CdrLabReport report,
                                           com.health.datacenter.data.entity.CdrLabResult result, Long userId) {
        List<LabAlertRule> rules = labAlertRuleRepository
                .findByItemCodeAndRuleTypeAndEnabledTrue(result.getItemCode(), "CRITICAL");

        if (rules.isEmpty()) {
            return null;
        }

        BigDecimal numericValue = parseNumericValue(result.getResultValue());
        if (numericValue == null) {
            return null;
        }

        for (LabAlertRule rule : rules) {
            if ((rule.getMaxThreshold() != null && numericValue.compareTo(rule.getMaxThreshold()) > 0) ||
                    (rule.getMinThreshold() != null && numericValue.compareTo(rule.getMinThreshold()) < 0)) {

                return LabAlertDTO.builder()
                        .patientId(report.getPatientId())
                        .userId(userId)
                        .reportId(report.getReportId())
                        .reportNo(report.getReportNo())
                        .itemCode(result.getItemCode())
                        .itemName(result.getItemName())
                        .currentValue(result.getResultValue())
                        .referenceRange(result.getReferenceRange())
                        .alertType("CRITICAL")
                        .alertTypeDesc("危急值")
                        .severity("CRITICAL")
                        .severityDesc("严重")
                        .message(String.format("危急值预警：%s 检测值为 %s %s，超过危急阈值",
                                result.getItemName(),
                                result.getResultValue(),
                                result.getResultUnit() != null ? result.getResultUnit() : ""))
                        .recommendation(rule.getRecommendation())
                        .isRead(false)
                        .isResolved(false)
                        .alertTime(LocalDateTime.now())
                        .ruleId(rule.getId())
                        .ruleName(rule.getRuleName())
                        .build();
            }
        }

        return null;
    }

    /**
     * 检查异常值
     */
    private LabAlertDTO checkAbnormalValue(com.health.datacenter.data.entity.CdrLabReport report,
                                           com.health.datacenter.data.entity.CdrLabResult result, Long userId) {
        // 如果已经有异常标识且不是危急值
        if (!isAbnormal(result.getAbnormalFlag()) || isCritical(result)) {
            return null;
        }

        List<LabAlertRule> rules = labAlertRuleRepository
                .findByItemCodeAndRuleTypeAndEnabledTrue(result.getItemCode(), "ABNORMAL");

        if (rules.isEmpty()) {
            return null;
        }

        // 获取最高严重程度的规则
        LabAlertRule highestRule = rules.stream()
                .max(Comparator.comparing(r -> getSeverityPriority(r.getSeverity())))
                .orElse(null);

        if (highestRule == null) {
            return null;
        }

        return LabAlertDTO.builder()
                .patientId(report.getPatientId())
                .userId(userId)
                .reportId(report.getReportId())
                .reportNo(report.getReportNo())
                .itemCode(result.getItemCode())
                .itemName(result.getItemName())
                .currentValue(result.getResultValue())
                .referenceRange(result.getReferenceRange())
                .alertType("ABNORMAL")
                .alertTypeDesc("异常值")
                .severity(highestRule.getSeverity())
                .severityDesc(getSeverityDesc(highestRule.getSeverity()))
                .message(String.format("异常值预警：%s 检测值为 %s %s，超出参考范围",
                        result.getItemName(),
                        result.getResultValue(),
                        result.getResultUnit() != null ? result.getResultUnit() : ""))
                .recommendation(highestRule.getRecommendation())
                .isRead(false)
                .isResolved(false)
                .alertTime(LocalDateTime.now())
                .ruleId(highestRule.getId())
                .ruleName(highestRule.getRuleName())
                .build();
    }

    /**
     * 检查趋势预警
     */
    private LabAlertDTO checkTrendForResult(com.health.datacenter.data.entity.CdrLabReport report,
                                           com.health.datacenter.data.entity.CdrLabResult result, Long userId) {
        List<LabAlertRule> rules = labAlertRuleRepository
                .findByItemCodeAndRuleTypeAndEnabledTrue(result.getItemCode(), "TREND");

        if (rules.isEmpty()) {
            return null;
        }

        LabAlertDTO trendAlert = checkTrendAlert(report.getPatientId(), result.getItemCode());
        if (trendAlert != null) {
            trendAlert.setUserId(userId);
            trendAlert.setReportId(report.getReportId());
            trendAlert.setReportNo(report.getReportNo());
        }

        return trendAlert;
    }

    /**
     * 保存预警
     */
    private LabAlertDTO saveAlert(LabAlertDTO alertDTO) {
        AnomalyAlert alert = new AnomalyAlert();
        alert.setUserId(alertDTO.getUserId());
        alert.setDataType("LAB");
        alert.setMetricName(alertDTO.getItemCode() + ":" + alertDTO.getItemName());
        alert.setDetectedValue(alertDTO.getCurrentValue());
        alert.setNormalMin(extractMinFromRange(alertDTO.getReferenceRange()));
        alert.setNormalMax(extractMaxFromRange(alertDTO.getReferenceRange()));
        alert.setAlertType(alertDTO.getAlertType());
        alert.setSeverity(alertDTO.getSeverity());
        alert.setMessage(alertDTO.getMessage());
        alert.setIsRead(false);
        alert.setIsResolved(false);

        AnomalyAlert saved = anomalyAlertRepository.save(alert);
        alertDTO.setAlertId(saved.getId());

        return alertDTO;
    }

    /**
     * 从规则构建预警
     */
    private LabAlertDTO buildAlertFromRule(LabAlertRule rule, String patientId, String itemCode,
                                           String value, String alertSubType, String message) {
        return LabAlertDTO.builder()
                .patientId(patientId)
                .itemCode(itemCode)
                .itemName(rule.getItemName())
                .currentValue(value)
                .alertType(rule.getRuleType())
                .alertTypeDesc(getAlertTypeDesc(rule.getRuleType()))
                .severity(rule.getSeverity())
                .severityDesc(getSeverityDesc(rule.getSeverity()))
                .message(message)
                .recommendation(rule.getRecommendation())
                .isRead(false)
                .isResolved(false)
                .alertTime(LocalDateTime.now())
                .ruleId(rule.getId())
                .ruleName(rule.getRuleName())
                .build();
    }

    /**
     * 获取健康档案ID
     */
    private Long getHealthProfileId(String patientId) {
        List<CdrHealthProfileLink> links = cdrHealthProfileLinkRepository
                .findByPatientIdAndVerified(patientId, true);

        if (links.isEmpty()) {
            throw new BusinessException("未找到关联的健康档案: " + patientId);
        }

        return links.get(0).getHealthProfileId();
    }

    /**
     * 转换规则实体为DTO
     */
    private LabAlertRuleDTO convertRuleToDTO(LabAlertRule entity) {
        LabAlertRuleDTO dto = new LabAlertRuleDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * 转换规则DTO为实体
     */
    private LabAlertRule convertRuleToEntity(LabAlertRuleDTO dto) {
        LabAlertRule entity = new LabAlertRule();
        BeanUtils.copyProperties(dto, entity);
        return entity;
    }

    /**
     * 转换异常预警实体为DTO
     */
    private LabAlertDTO convertAnomalyAlertToDTO(AnomalyAlert entity) {
        return LabAlertDTO.builder()
                .alertId(entity.getId())
                .userId(entity.getUserId())
                .alertType(entity.getAlertType())
                .severity(entity.getSeverity())
                .message(entity.getMessage())
                .isRead(entity.getIsRead())
                .isResolved(entity.getIsResolved())
                .resolvedAt(entity.getResolvedAt())
                .alertTime(entity.getCreatedAt())
                .build();
    }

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
     * 从参考范围提取最小值
     */
    private String extractMinFromRange(String range) {
        if (range == null || range.isEmpty()) {
            return null;
        }
        String[] parts = range.split("-");
        if (parts.length >= 1) {
            return parts[0].trim();
        }
        return null;
    }

    /**
     * 从参考范围提取最大值
     */
    private String extractMaxFromRange(String range) {
        if (range == null || range.isEmpty()) {
            return null;
        }
        String[] parts = range.split("-");
        if (parts.length >= 2) {
            return parts[1].trim();
        }
        return null;
    }

    /**
     * 判断是否异常
     */
    private boolean isAbnormal(String abnormalFlag) {
        return abnormalFlag != null &&
                !"N".equals(abnormalFlag) &&
                !"".equals(abnormalFlag);
    }

    /**
     * 判断是否危急值
     */
    private boolean isCritical(com.health.datacenter.data.entity.CdrLabResult result) {
        return "HH".equals(result.getAbnormalFlag()) ||
                "LL".equals(result.getAbnormalFlag()) ||
                "!!".equals(result.getAbnormalIndicator());
    }

    /**
     * 获取严重程度优先级
     */
    private int getSeverityPriority(String severity) {
        return switch (severity) {
            case "CRITICAL" -> 4;
            case "HIGH" -> 3;
            case "MEDIUM" -> 2;
            case "LOW" -> 1;
            default -> 0;
        };
    }

    /**
     * 获取预警类型描述
     */
    private String getAlertTypeDesc(String alertType) {
        return switch (alertType) {
            case "CRITICAL" -> "危急值";
            case "ABNORMAL" -> "异常";
            case "TREND" -> "趋势异常";
            case "DELTA" -> "变化异常";
            default -> alertType;
        };
    }

    /**
     * 获取严重程度描述
     */
    private String getSeverityDesc(String severity) {
        return switch (severity) {
            case "CRITICAL" -> "严重";
            case "HIGH" -> "高";
            case "MEDIUM" -> "中";
            case "LOW" -> "低";
            default -> "未知";
        };
    }
}
