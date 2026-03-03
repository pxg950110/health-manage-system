package com.health.alert.notification;

import com.health.alert.entity.Alert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 多渠道通知服务
 * 支持APP推送、短信、电话通知
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MultiChannelNotifier {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${notification.email.enabled:true}")
    private boolean emailEnabled;

    @Value("${notification.sms.enabled:true}")
    private boolean smsEnabled;

    @Value("${notification.app.enabled:true}")
    private boolean appPushEnabled;

    @Value("${notification.call.enabled:false}")
    private boolean callEnabled;

    @Value("${kafka.topic.notification:notification}")
    private String notificationTopic;

    private final JavaMailSender mailSender;

    @Value("${spring.mail.from:noreply@health.com}")
    private String fromEmail;

    /**
     * 发送预警通知
     *
     * @param alert   预警信息
     * @param channels 通知渠道
     */
    public void sendAlertNotification(Alert alert, NotificationChannel... channels) {
        if (channels == null || channels.length == 0) {
            // 使用默认渠道
            sendToDefaultChannels(alert);
        } else {
            for (NotificationChannel channel : channels) {
                switch (channel) {
                    case APP_PUSH -> sendAppPush(alert);
                    case SMS -> sendSms(alert);
                    case EMAIL -> sendEmail(alert);
                    case CALL -> sendCall(alert);
                }
            }
        }
    }

    /**
     * 发送到默认渠道
     */
    private void sendToDefaultChannels(Alert alert) {
        // APP推送
        if (appPushEnabled) {
            sendAppPush(alert);
        }

        // 根据预警级别决定是否发送短信
        if (smsEnabled && isHighPriority(alert)) {
            sendSms(alert);
        }

        // 红色预警发送电话通知
        if (callEnabled && "red".equals(alert.getAlertLevel())) {
            sendCall(alert);
        }
    }

    /**
     * 发送APP推送
     */
    public void sendAppPush(Alert alert) {
        try {
            Map<String, Object> push = new HashMap<>();
            push.put("type", "ALERT");
            push.put("title", alert.getTitle());
            push.put("body", alert.getMessage());
            push.put("alertId", alert.getId());
            push.put("alertLevel", alert.getAlertLevel());
            push.put("timestamp", LocalDateTime.now().toString());

            String pushJson = convertToJson(push);

            kafkaTemplate.send(notificationTopic, "push-" + alert.getPatientId(), pushJson);

            log.info("发送APP推送: alertId={}, patientId={}", alert.getId(), alert.getPatientId());

        } catch (Exception e) {
            log.error("发送APP推送失败: alertId={}", alert.getId(), e);
        }
    }

    /**
     * 发送短信
     */
    public void sendSms(Alert alert) {
        try {
            Map<String, Object> sms = new HashMap<>();
            sms.put("type", "SMS");
            sms.put("template", "ALERT_NOTIFICATION");
            sms.put("params", Map.of(
                    "title", alert.getTitle(),
                    "message", alert.getMessage(),
                    "alertLevel", alert.getAlertLevel()
            ));

            String smsJson = convertToJson(sms);

            kafkaTemplate.send(notificationTopic, "sms-" + alert.getPatientId(), smsJson);

            log.info("发送短信通知: alertId={}, patientId={}", alert.getId(), alert.getPatientId());

        } catch (Exception e) {
            log.error("发送短信失败: alertId={}", alert.getId(), e);
        }
    }

    /**
     * 发送邮件
     */
    public void sendEmail(Alert alert) {
        if (!emailEnabled || mailSender == null) {
            log.debug("邮件通知未启用");
            return;
        }

        try {
            // TODO: 从患者信息获取邮箱
            String toEmail = "patient@example.com";

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject(alert.getTitle());
            message.setText(buildEmailContent(alert));

            mailSender.send(message);

            log.info("发送邮件通知: alertId={}, to={}", alert.getId(), toEmail);

        } catch (Exception e) {
            log.error("发送邮件失败: alertId={}", alert.getId(), e);
        }
    }

    /**
     * 发起电话通知
     */
    public void sendCall(Alert alert) {
        try {
            Map<String, Object> call = new HashMap<>();
            call.put("type", "CALL");
            call.put("priority", alert.getPriority());
            call.put("message", alert.getMessage());
            call.put("alertLevel", alert.getAlertLevel());

            String callJson = convertToJson(call);

            kafkaTemplate.send(notificationTopic, "call-" + alert.getPatientId(), callJson);

            log.info("发起电话通知: alertId={}, patientId={}", alert.getId(), alert.getPatientId());

        } catch (Exception e) {
            log.error("发起电话通知失败: alertId={}", alert.getId(), e);
        }
    }

    /**
     * 发送批量通知
     */
    public void sendBatchNotifications(java.util.List<Alert> alerts) {
        for (Alert alert : alerts) {
            try {
                sendAlertNotification(alert);
            } catch (Exception e) {
                log.error("发送通知失败: alertId={}", alert.getId(), e);
            }
        }
    }

    /**
     * 判断是否为高优先级预警
     */
    private boolean isHighPriority(Alert alert) {
        return "HIGH".equals(alert.getPriority())
                || "CRITICAL".equals(alert.getPriority())
                || "red".equals(alert.getAlertLevel())
                || "orange".equals(alert.getAlertLevel());
    }

    /**
     * 构建邮件内容
     */
    private String buildEmailContent(Alert alert) {
        StringBuilder content = new StringBuilder();
        content.append("尊敬的用户：\n\n");
        content.append("您好！您的健康预警信息如下：\n\n");
        content.append("预警标题：").append(alert.getTitle()).append("\n");
        content.append("预警级别：").append(alert.getAlertLevel()).append("\n");
        content.append("预警内容：").append(alert.getMessage()).append("\n");
        content.append("创建时间：").append(alert.getCreatedTime()).append("\n\n");
        content.append("请及时关注健康状况，如有疑问请咨询医生。\n\n");
        content.append("感谢您使用健康管理系统！");
        return content.toString();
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
     * 通知渠道枚举
     */
    public enum NotificationChannel {
        APP_PUSH,   // APP推送
        SMS,        // 短信
        EMAIL,      // 邮件
        CALL        // 电话
    }
}
