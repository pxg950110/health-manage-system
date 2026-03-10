package com.health.datacenter.alert.service;

import com.health.datacenter.alert.engine.LabAlertRuleEngine;
import com.health.datacenter.alert.engine.LabAlertRuleEngine.LabAlertRule;
import com.health.datacenter.alert.entity.Alert;
import com.health.datacenter.alert.repository.AlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 检验预警触发服务
 * 检验报告同步后自动触发预警
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LabAlertTriggerService {

    private final AlertRepository alertRepository;
    private final LabAlertRuleEngine ruleEngine;

    /**
     * 检验报告同步后触发预警检查
     *
     * @param patientId   患者ID
     * @param reportId    报告ID
     * @param itemCode    检验项目编码
     * @param itemName    检验项目名称
     * @param resultValue 检验结果值
     * @param unit        单位
     * @param reportDate  报告日期
     */
    @Transactional
    public void triggerAlertOnLabResult(Long patientId, String reportId,
                                         String itemCode, String itemName,
                                         Double resultValue, String unit,
                                         LocalDateTime reportDate) {

        // 评估检验结果
        List<LabAlertRule> matchedRules = ruleEngine.evaluate(itemCode, resultValue, unit);

        if (matchedRules.isEmpty()) {
            log.debug("检验结果正常，无需预警: patientId={}, itemCode={}, value={}",
                    patientId, itemCode, resultValue);
            return;
        }

        // 按优先级排序：red > orange > yellow
        matchedRules.sort((a, b) -> {
            int priorityA = getPriority(a.getAlertLevel());
            int priorityB = getPriority(b.getAlertLevel());
            return Integer.compare(priorityB, priorityA);
        });

        // 创建预警（只创建最高级别的）
        LabAlertRule highestRule = matchedRules.get(0);
        createAlert(patientId, reportId, itemCode, itemName, resultValue,
                unit, highestRule, reportDate);

        log.info("触发检验预警: patientId={}, itemCode={}, level={}, value={}",
                patientId, itemCode, highestRule.getAlertLevel(), resultValue);
    }

    /**
     * 批量触发预警检查
     *
     * @param labResults 检验结果列表
     */
    @Transactional
    public void batchTriggerAlerts(List<LabResult> labResults) {
        for (LabResult result : labResults) {
            try {
                triggerAlertOnLabResult(
                        result.getPatientId(),
                        result.getReportId(),
                        result.getItemCode(),
                        result.getItemName(),
                        result.getResultValue(),
                        result.getUnit(),
                        result.getReportDate()
                );
            } catch (Exception e) {
                log.error("触发检验预警失败: itemCode={}", result.getItemCode(), e);
            }
        }
    }

    /**
     * 创建预警
     */
    private void createAlert(Long patientId, String reportId,
                              String itemCode, String itemName,
                              Double resultValue, String unit,
                              LabAlertRule rule, LocalDateTime reportDate) {

        // 检查是否已存在相同检验项目的未处理预警
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        Long existingCount = alertRepository.countRecentAlerts(
                patientId,
                Alert.AlertType.BLOOD_GLUCOSE,
                List.of(Alert.AlertStatus.PENDING, Alert.AlertStatus.PROCESSING),
                oneHourAgo
        );

        if (existingCount > 0) {
            log.debug("患者存在未处理预警，跳过创建: patientId={}", patientId);
            return;
        }

        Alert alert = new Alert();
        alert.setPatientId(patientId);
        alert.setAlertType(Alert.AlertType.BLOOD_GLUCOSE); // 使用合适的枚举值
        alert.setSeverity(mapLevelToSeverity(rule.getAlertLevel()));
        alert.setTitle(String.format("检验异常: %s", itemName));
        alert.setDescription(buildAlertMessage(itemName, resultValue, unit, rule));
        alert.setHealthData(String.format("{\"reportId\":\"%s\",\"itemCode\":\"%s\",\"itemName\":\"%s\"}", reportId, itemCode, itemName));
        alert.setStatus(Alert.AlertStatus.PENDING);
        alert.setCurrentValue(resultValue);
        alert.setReferenceRange(unit);
        alert.setCreatedAt(LocalDateTime.now());

        alertRepository.save(alert);
    }

    /**
     * 构建预警消息
     */
    private String buildAlertMessage(String itemName, Double value, String unit, LabAlertRule rule) {
        return String.format("%s检验结果异常：%.2f %s，%s",
                itemName, value, unit != null ? unit : "", rule.getMessage());
    }

    /**
     * 映射预警级别到严重程度
     */
    private Alert.AlertSeverity mapLevelToSeverity(String level) {
        return switch (level) {
            case "red" -> Alert.AlertSeverity.CRITICAL;
            case "orange" -> Alert.AlertSeverity.HIGH;
            case "yellow" -> Alert.AlertSeverity.MEDIUM;
            default -> Alert.AlertSeverity.LOW;
        };
    }

    /**
     * 获取预警级别优先级
     */
    private int getPriority(String level) {
        return switch (level) {
            case "red" -> 3;
            case "orange" -> 2;
            case "yellow" -> 1;
            default -> 0;
        };
    }

    /**
     * 检验结果数据类
     */
    public static class LabResult {
        private Long patientId;
        private String reportId;
        private String itemCode;
        private String itemName;
        private Double resultValue;
        private String unit;
        private LocalDateTime reportDate;

        // Getters and Setters
        public Long getPatientId() {
            return patientId;
        }

        public void setPatientId(Long patientId) {
            this.patientId = patientId;
        }

        public String getReportId() {
            return reportId;
        }

        public void setReportId(String reportId) {
            this.reportId = reportId;
        }

        public String getItemCode() {
            return itemCode;
        }

        public void setItemCode(String itemCode) {
            this.itemCode = itemCode;
        }

        public String getItemName() {
            return itemName;
        }

        public void setItemName(String itemName) {
            this.itemName = itemName;
        }

        public Double getResultValue() {
            return resultValue;
        }

        public void setResultValue(Double resultValue) {
            this.resultValue = resultValue;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }

        public LocalDateTime getReportDate() {
            return reportDate;
        }

        public void setReportDate(LocalDateTime reportDate) {
            this.reportDate = reportDate;
        }
    }
}
