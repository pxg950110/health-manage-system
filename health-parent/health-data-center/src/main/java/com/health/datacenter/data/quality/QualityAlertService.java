package com.health.datacenter.data.quality;

import com.health.datacenter.data.metrics.DataQualityMetrics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据质量告警服务
 * 质量异常时发送告警
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnBean(JavaMailSender.class)
public class QualityAlertService {

    private final QualityReportService qualityReportService;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${quality.alert.enabled:true}")
    private boolean alertEnabled;

    @Value("${quality.alert.threshold:85.0}")
    private double alertThreshold;

    @Value("${quality.alert.email.recipients:admin@health.com}")
    private String emailRecipients;

    @Value("${kafka.topic.quality-alert:quality-alert}")
    private String qualityAlertTopic;

    private final JavaMailSender mailSender;

    @Value("${spring.mail.from:noreply@health.com}")
    private String fromEmail;

    /**
     * 检查并发送告警
     */
    public void checkAndSendAlert(QualityReportService.QualityReport report) {
        if (!alertEnabled) {
            log.debug("数据质量告警未启用");
            return;
        }

        if (report.getOverallScore() < alertThreshold) {
            sendQualityAlert(report);
        } else {
            log.debug("数据质量正常，无需告警: score={}", report.getOverallScore());
        }
    }

    /**
     * 发送质量告警
     */
    private void sendQualityAlert(QualityReportService.QualityReport report) {
        log.warn("数据质量告警触发: score={}, threshold={}",
                report.getOverallScore(), alertThreshold);

        // 发送Kafka消息
        sendKafkaAlert(report);

        // 发送邮件告警
        sendEmailAlert(report);

        // 记录告警
        logAlert(report);
    }

    /**
     * 发送Kafka告警消息
     */
    private void sendKafkaAlert(QualityReportService.QualityReport report) {
        try {
            Map<String, Object> alert = new HashMap<>();
            alert.put("type", "QUALITY_ALERT");
            alert.put("reportType", report.getReportType().toString());
            alert.put("score", report.getOverallScore());
            alert.put("level", report.getOverallLevel());
            alert.put("criticalCount", report.getCriticalIssueCount());
            alert.put("warningCount", report.getWarningIssueCount());
            alert.put("reportDate", report.getReportDate().toString());
            alert.put("timestamp", LocalDateTime.now().toString());

            String alertJson = convertToJson(alert);
            kafkaTemplate.send(qualityAlertTopic, alertJson);

            log.info("质量告警Kafka消息已发送");

        } catch (Exception e) {
            log.error("发送Kafka告警失败", e);
        }
    }

    /**
     * 发送邮件告警
     */
    private void sendEmailAlert(QualityReportService.QualityReport report) {
        if (mailSender == null) {
            log.debug("邮件发送器未配置");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(emailRecipients.split(","));
            message.setSubject(String.format("数据质量告警 - %s",
                    report.getReportType().getDescription()));
            message.setText(buildEmailContent(report));

            mailSender.send(message);

            log.info("质量告警邮件已发送: recipients={}", emailRecipients);

        } catch (Exception e) {
            log.error("发送邮件告警失败", e);
        }
    }

    /**
     * 构建邮件内容
     */
    private String buildEmailContent(QualityReportService.QualityReport report) {
        StringBuilder content = new StringBuilder();
        content.append("数据质量告警通知\n\n");
        content.append("报告类型: ").append(report.getReportType().getDescription()).append("\n");
        content.append("报告日期: ").append(report.getReportDate()).append("\n");
        content.append("检查时间: ").append(report.getCheckTime()).append("\n");
        content.append("总体得分: ").append(String.format("%.2f", report.getOverallScore())).append("\n");
        content.append("质量等级: ").append(report.getOverallLevel()).append("\n");
        content.append("严重问题数: ").append(report.getCriticalIssueCount()).append("\n");
        content.append("警告问题数: ").append(report.getWarningIssueCount()).append("\n\n");

        if (report.getOverallScore() < alertThreshold) {
            content.append("【警告】数据质量低于阈值(").append(alertThreshold).append(")，请及时处理！\n\n");
        }

        content.append("请登录系统查看详细报告。\n");
        content.append("感谢您的关注！");

        return content.toString();
    }

    /**
     * 记录告警日志
     */
    private void logAlert(QualityReportService.QualityReport report) {
        log.warn("=== 数据质量告警 ===");
        log.warn("报告类型: {}", report.getReportType().getDescription());
        log.warn("总体得分: {}", String.format("%.2f", report.getOverallScore()));
        log.warn("质量等级: {}", report.getOverallLevel());
        log.warn("严重问题: {}", report.getCriticalIssueCount());
        log.warn("警告问题: {}", report.getWarningIssueCount());
        log.warn("告警时间: {}", LocalDateTime.now());
        log.warn("==================");
    }

    /**
     * 发送指标级别告警
     */
    public void sendMetricAlert(List<DataQualityMetrics> metrics) {
        for (DataQualityMetrics metric : metrics) {
            if (metric.getLevel() == DataQualityMetrics.MetricLevel.CRITICAL) {
                log.warn("严重质量问题: {} - {} 得分={}",
                        metric.getMetricName(),
                        metric.getMetricType(),
                        metric.getScore());
            }
        }
    }

    /**
     * 转换为JSON
     */
    private String convertToJson(Map<String, Object> data) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.writeValueAsString(data);
        } catch (Exception e) {
            log.error("JSON转换失败", e);
            return "{}";
        }
    }

    /**
     * 设置告警阈值
     */
    public void setAlertThreshold(double threshold) {
        this.alertThreshold = threshold;
        log.info("数据质量告警阈值已更新: {}", threshold);
    }

    /**
     * 获取当前阈值
     */
    public double getAlertThreshold() {
        return alertThreshold;
    }
}
