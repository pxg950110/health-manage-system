package com.health.datacenter.data.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.common.context.UserContext;
import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.AlertPreferenceDTO;
import com.health.datacenter.data.dto.AlertRuleDTO;
import com.health.datacenter.data.dto.AnomalyAlertDTO;
import com.health.datacenter.data.entity.DataAlertRule;
import com.health.datacenter.data.entity.AlertPreference;
import com.health.datacenter.data.entity.AnomalyAlert;
import com.health.datacenter.data.entity.HealthRecord;
import com.health.datacenter.data.repository.DataAlertRuleRepository;
import com.health.datacenter.data.repository.AlertPreferenceRepository;
import com.health.datacenter.data.repository.AnomalyAlertRepository;
import com.health.datacenter.data.repository.HealthRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnomalyDetectionService {

    private final HealthRecordRepository healthRecordRepository;
    private final AnomalyAlertRepository anomalyAlertRepository;
    private final DataAlertRuleRepository alertRuleRepository;
    private final AlertPreferenceRepository alertPreferenceRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void detectAnomaliesByRecordId(Long recordId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        HealthRecord record = healthRecordRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException("健康记录不存在"));

        if (!record.getPatientId().equals(userId)) {
            throw new BusinessException("无权操作该记录");
        }

        detectAnomalies(record);
    }

    @Transactional
    public void detectAnomalies(HealthRecord record) {
        Long patientId = record.getPatientId();
        if (patientId == null) {
            patientId = UserContext.getUserId();
        }

        if (patientId == null) {
            log.warn("用户未登录，跳过异常检测");
            return;
        }

        AlertPreference preference = getAlertPreference(patientId);
        if (preference != null && isQuietHours(preference)) {
            log.debug("当前处于免打扰时段，跳过告警检测");
            return;
        }

        try {
            JsonNode dataNode = objectMapper.readTree(record.getContent());
            detectNumericAnomalies(dataNode, record, patientId, preference);
        } catch (Exception e) {
            log.error("解析健康数据失败: recordId={}", record.getId(), e);
        }
    }

    private void detectNumericAnomalies(JsonNode dataNode, HealthRecord record, Long patientId, AlertPreference preference) {
        dataNode.fields().forEachRemaining(entry -> {
            String metricName = entry.getKey();
            JsonNode valueNode = entry.getValue();

            if (!valueNode.isNumber()) {
                return;
            }

            BigDecimal value = valueNode.decimalValue();
            String recordType = record.getRecordType();

            List<DataAlertRule> rules = getAlertRules(patientId, recordType, metricName);
            if (rules.isEmpty()) {
                return;
            }

            for (DataAlertRule rule : rules) {
                if (Boolean.FALSE.equals(rule.getIsEnabled())) {
                    continue;
                }

                AnomalyAlert alert = evaluateRule(rule, value, metricName, record);
                if (alert != null) {
                    alert.setUserId(patientId);
                    alert.setSeverity(rule.getSeverity());
                    saveAlert(alert, preference);
                }
            }
        });
    }

    private AnomalyAlert evaluateRule(DataAlertRule rule, BigDecimal value, String metricName, HealthRecord record) {
        String ruleType = rule.getRuleType();
        String severity = rule.getSeverity();

        return switch (ruleType) {
            case "range" -> checkRangeRule(rule, value, metricName, severity);
            case "change_rate" -> checkChangeRateRule(rule, value, record, metricName, severity);
            case "pattern" -> checkPatternRule(rule, value, metricName, severity);
            default -> null;
        };
    }

    private AnomalyAlert checkRangeRule(DataAlertRule rule, BigDecimal value, String metricName, String severity) {
        try {
            BigDecimal minValue = new BigDecimal(rule.getMinValue());
            BigDecimal maxValue = new BigDecimal(rule.getMaxValue());

            if (value.compareTo(minValue) < 0 || value.compareTo(maxValue) > 0) {
                AnomalyAlert alert = new AnomalyAlert();
                alert.setAlertType("range");
                alert.setMetricName(metricName);
                alert.setDetectedValue(value.toString());
                alert.setNormalMin(rule.getMinValue());
                alert.setNormalMax(rule.getMaxValue());
                alert.setSeverity(severity);
                alert.setMessage(String.format("值 %s 超出正常范围 [%s, %s]", value, minValue, maxValue));
                return alert;
            }
        } catch (NumberFormatException e) {
            log.warn("解析规则值失败: ruleId={}", rule.getId(), e);
        }
        return null;
    }

    private AnomalyAlert checkChangeRateRule(DataAlertRule rule, BigDecimal value, HealthRecord record, String metricName, String severity) {
        List<HealthRecord> history = getRecentHealthRecords(record.getPatientId(), record.getRecordType(), 10);

        if (history.size() < 2) {
            return null;
        }

        try {
            BigDecimal threshold = new BigDecimal(rule.getChangeRateThreshold());
            BigDecimal changeRate = calculateChangeRate(history, metricName);

            if (changeRate.abs().compareTo(threshold) > 0) {
                AnomalyAlert alert = new AnomalyAlert();
                alert.setAlertType("change_rate");
                alert.setMetricName(metricName);
                alert.setDetectedValue(value.toString());
                alert.setSeverity(severity);
                alert.setMessage(String.format("值变化率 %.2f%% 超过阈值 %s%%", changeRate.multiply(BigDecimal.valueOf(100)), threshold));
                return alert;
            }
        } catch (Exception e) {
            log.warn("检查变化率规则失败: ruleId={}", rule.getId(), e);
        }
        return null;
    }

    private AnomalyAlert checkPatternRule(DataAlertRule rule, BigDecimal value, String metricName, String severity) {
        try {
            BigDecimal minValue = new BigDecimal(rule.getMinValue());
            BigDecimal maxValue = new BigDecimal(rule.getMaxValue());

            boolean matchesPattern = (value.compareTo(minValue) < 0) || (value.compareTo(maxValue) > 0);

            if (matchesPattern) {
                AnomalyAlert alert = new AnomalyAlert();
                alert.setAlertType("pattern");
                alert.setMetricName(metricName);
                alert.setDetectedValue(value.toString());
                alert.setSeverity(severity);
                alert.setMessage(String.format("值 %s 匹配异常模式", value));
                return alert;
            }
        } catch (Exception e) {
            log.warn("检查模式规则失败: ruleId={}", rule.getId(), e);
        }
        return null;
    }

    private BigDecimal calculateChangeRate(List<HealthRecord> history, String metricName) {
        if (history.size() < 2) {
            return BigDecimal.ZERO;
        }

        try {
            List<BigDecimal> values = new ArrayList<>();
            for (HealthRecord record : history) {
                JsonNode dataNode = objectMapper.readTree(record.getContent());
                JsonNode metricNode = dataNode.get(metricName);
                if (metricNode != null && metricNode.isNumber()) {
                    values.add(metricNode.decimalValue());
                }
            }

            if (values.isEmpty()) {
                return BigDecimal.ZERO;
            }

            BigDecimal earliest = values.get(0);
            BigDecimal latest = values.get(values.size() - 1);

            if (earliest.compareTo(BigDecimal.ZERO) == 0) {
                return BigDecimal.ZERO;
            }

            return latest.subtract(earliest)
                    .divide(earliest, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        } catch (Exception e) {
            log.warn("计算变化率失败: metricName={}", metricName, e);
            return BigDecimal.ZERO;
        }
    }

    private List<DataAlertRule> getAlertRules(Long userId, String recordType, String metricName) {
        return alertRuleRepository.findByUserIdAndDataTypeAndMetricNameAndIsEnabledTrue(userId, recordType, metricName);
    }

    private List<HealthRecord> getRecentHealthRecords(Long patientId, String recordType, int limit) {
        PageRequest pageRequest = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "recordDate"));
        Page<HealthRecord> page = healthRecordRepository.findByPatientIdAndRecordType(patientId, recordType, pageRequest);
        return page.getContent();
    }

    private AlertPreference getAlertPreference(Long userId) {
        return alertPreferenceRepository.findByUserId(userId).orElse(null);
    }

    private boolean isQuietHours(AlertPreference preference) {
        if (preference == null || preference.getQuietHoursStart() == null || preference.getQuietHoursEnd() == null) {
            return false;
        }

        try {
            LocalDateTime now = LocalDateTime.now();
            String[] start = preference.getQuietHoursStart().split(":");
            String[] end = preference.getQuietHoursEnd().split(":");

            int startHour = Integer.parseInt(start[0]);
            int startMinute = Integer.parseInt(start[1]);
            int endHour = Integer.parseInt(end[0]);
            int endMinute = Integer.parseInt(end[1]);

            int currentHour = now.getHour();
            int currentMinute = now.getMinute();

            if (startHour <= endHour) {
                return (currentHour > startHour || (currentHour == startHour && currentMinute >= startMinute))
                        && (currentHour < endHour || (currentHour == endHour && currentMinute < endMinute));
            } else {
                return (currentHour > startHour || currentHour < endHour);
            }
        } catch (Exception e) {
            log.warn("解析免打扰时段失败", e);
            return false;
        }
    }

    @Transactional
    public void saveAlert(AnomalyAlert alert, AlertPreference preference) {
        anomalyAlertRepository.save(alert);

        if (preference != null) {
            sendNotification(alert, preference);
        }

        log.info("异常告警已创建: alertType={}, metricName={}, userId={}",
                alert.getAlertType(), alert.getMetricName(), alert.getUserId());
    }

    private void sendNotification(AnomalyAlert alert, AlertPreference preference) {
        String message = buildAlertMessage(alert);

        if (Boolean.TRUE.equals(preference.getEmailEnabled())) {
            log.info("发送邮件通知: userId={}, message={}", alert.getUserId(), message);
        }

        if (Boolean.TRUE.equals(preference.getSmsEnabled())) {
            log.info("发送短信通知: userId={}, message={}", alert.getUserId(), message);
        }

        if (Boolean.TRUE.equals(preference.getPushEnabled())) {
            log.info("发送推送通知: userId={}, message={}", alert.getUserId(), message);
        }
    }

    private String buildAlertMessage(AnomalyAlert alert) {
        return String.format("【健康异常提醒】%s: %s",
                getMetricDisplayName(alert.getMetricName()),
                alert.getMessage());
    }

    private String getMetricDisplayName(String metricName) {
        return switch (metricName) {
            case "heartRate" -> "心率";
            case "bloodPressure.systolic" -> "收缩压";
            case "bloodPressure.diastolic" -> "舒张压";
            case "bloodSugar" -> "血糖";
            case "temperature" -> "体温";
            case "weight" -> "体重";
            case "height" -> "身高";
            default -> metricName;
        };
    }

    public List<AnomalyAlertDTO> getUserAlerts(Integer current, Integer size) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        PageRequest pageRequest = PageRequest.of(current - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<AnomalyAlert> page = anomalyAlertRepository.findByUserId(userId, pageRequest);

        return page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void markAlertAsRead(Long alertId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        AnomalyAlert alert = anomalyAlertRepository.findById(alertId)
                .orElseThrow(() -> new BusinessException("告警不存在"));

        if (!alert.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该告警");
        }

        alert.setIsRead(true);
        anomalyAlertRepository.save(alert);
    }

    @Transactional
    public void markAlertAsResolved(Long alertId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        AnomalyAlert alert = anomalyAlertRepository.findById(alertId)
                .orElseThrow(() -> new BusinessException("告警不存在"));

        if (!alert.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该告警");
        }

        alert.setIsResolved(true);
        alert.setResolvedAt(LocalDateTime.now());
        anomalyAlertRepository.save(alert);
    }

    @Transactional
    public void createAlertRule(AlertRuleDTO request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        DataAlertRule rule = new DataAlertRule();
        rule.setUserId(userId);
        rule.setDataType(request.getDataType());
        rule.setMetricName(request.getMetricName());
        rule.setRuleType(request.getRuleType());
        rule.setMinValue(request.getMinValue() != null ? request.getMinValue().toString() : null);
        rule.setMaxValue(request.getMaxValue() != null ? request.getMaxValue().toString() : null);
        rule.setChangeRateThreshold(request.getChangeRateThreshold() != null ? request.getChangeRateThreshold().toString() : null);
        rule.setIsEnabled(true);
        rule.setSeverity(request.getSeverity());
        rule.setDescription(request.getDescription());

        alertRuleRepository.save(rule);
        log.info("告警规则创建成功: userId={}, dataType={}, metricName={}",
                userId, request.getDataType(), request.getMetricName());
    }

    @Transactional
    public void updateAlertRule(Long ruleId, AlertRuleDTO request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        DataAlertRule rule = alertRuleRepository.findById(ruleId)
                .orElseThrow(() -> new BusinessException("规则不存在"));

        if (!rule.getUserId().equals(userId)) {
            throw new BusinessException("无权修改该规则");
        }

        rule.setDataType(request.getDataType());
        rule.setMetricName(request.getMetricName());
        rule.setRuleType(request.getRuleType());
        rule.setMinValue(request.getMinValue() != null ? request.getMinValue().toString() : null);
        rule.setMaxValue(request.getMaxValue() != null ? request.getMaxValue().toString() : null);
        rule.setChangeRateThreshold(request.getChangeRateThreshold() != null ? request.getChangeRateThreshold().toString() : null);
        rule.setSeverity(request.getSeverity());
        rule.setDescription(request.getDescription());

        alertRuleRepository.save(rule);
        log.info("告警规则更新成功: ruleId={}", ruleId);
    }

    @Transactional
    public void deleteAlertRule(Long ruleId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        DataAlertRule rule = alertRuleRepository.findById(ruleId)
                .orElseThrow(() -> new BusinessException("规则不存在"));

        if (!rule.getUserId().equals(userId) && rule.getUserId() != null) {
            throw new BusinessException("无权删除该规则");
        }

        alertRuleRepository.delete(rule);
        log.info("告警规则删除成功: ruleId={}", ruleId);
    }

    public List<AlertRuleDTO> getUserAlertRules() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        List<DataAlertRule> rules = alertRuleRepository.findByUserId(userId);
        return rules.stream()
                .map(this::convertRuleToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void setAlertPreferences(AlertPreferenceDTO request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        alertPreferenceRepository.findByUserId(userId)
                .ifPresent(alertPreferenceRepository::delete);

        AlertPreference preference = new AlertPreference();
        preference.setUserId(userId);
        preference.setEmailEnabled(request.getEmailEnabled());
        preference.setSmsEnabled(request.getSmsEnabled());
        preference.setPushEnabled(request.getPushEnabled());
        preference.setFrequency(request.getFrequency());
        preference.setQuietHoursStart(request.getQuietHoursStart());
        preference.setQuietHoursEnd(request.getQuietHoursEnd());

        alertPreferenceRepository.save(preference);
        log.info("告警偏好设置成功: userId={}", userId);
    }

    public AlertPreferenceDTO getAlertPreferences() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        return alertPreferenceRepository.findByUserId(userId)
                .map(this::convertPreferenceToDTO)
                .orElseGet(this::createDefaultPreferences);
    }

    private AlertPreferenceDTO createDefaultPreferences() {
        AlertPreferenceDTO preference = new AlertPreferenceDTO();
        preference.setEmailEnabled(true);
        preference.setSmsEnabled(false);
        preference.setPushEnabled(true);
        preference.setFrequency("daily");
        preference.setQuietHoursStart("22:00:00");
        preference.setQuietHoursEnd("08:00:00");
        return preference;
    }

    private AnomalyAlertDTO convertToDTO(AnomalyAlert entity) {
        AnomalyAlertDTO dto = new AnomalyAlertDTO();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUserId());
        dto.setAlertType(entity.getAlertType());
        dto.setDataType(entity.getDataType());
        dto.setMetricName(entity.getMetricName());
        dto.setDetectedValue(entity.getDetectedValue());
        dto.setNormalMin(entity.getNormalMin());
        dto.setNormalMax(entity.getNormalMax());
        dto.setSeverity(entity.getSeverity());
        dto.setMessage(entity.getMessage());
        dto.setIsRead(entity.getIsRead());
        dto.setIsResolved(entity.getIsResolved());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setResolvedAt(entity.getResolvedAt());
        return dto;
    }

    private AlertRuleDTO convertRuleToDTO(DataAlertRule entity) {
        AlertRuleDTO dto = new AlertRuleDTO();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUserId());
        dto.setDataType(entity.getDataType());
        dto.setMetricName(entity.getMetricName());
        dto.setRuleType(entity.getRuleType());
        try {
            dto.setMinValue(entity.getMinValue() != null ? new BigDecimal(entity.getMinValue()) : null);
            dto.setMaxValue(entity.getMaxValue() != null ? new BigDecimal(entity.getMaxValue()) : null);
            dto.setChangeRateThreshold(entity.getChangeRateThreshold() != null ? new BigDecimal(entity.getChangeRateThreshold()) : null);
        } catch (NumberFormatException e) {
            log.warn("Failed to parse numeric values for ruleId={}", entity.getId(), e);
        }
        dto.setIsEnabled(entity.getIsEnabled());
        dto.setSeverity(entity.getSeverity());
        dto.setDescription(entity.getDescription());
        return dto;
    }

    private AlertPreferenceDTO convertPreferenceToDTO(AlertPreference entity) {
        AlertPreferenceDTO dto = new AlertPreferenceDTO();
        dto.setUserId(entity.getUserId());
        dto.setEmailEnabled(entity.getEmailEnabled());
        dto.setSmsEnabled(entity.getSmsEnabled());
        dto.setPushEnabled(entity.getPushEnabled());
        dto.setFrequency(entity.getFrequency());
        dto.setQuietHoursStart(entity.getQuietHoursStart());
        dto.setQuietHoursEnd(entity.getQuietHoursEnd());
        return dto;
    }
}
