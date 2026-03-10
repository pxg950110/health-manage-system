package com.health.datacenter.data.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 慢病建档通知服务
 * 通知患者已纳入慢病管理
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChronicDiseaseNotificationService {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${kafka.topic.notification:notification}")
    private String notificationTopic;

    @Value("${app.name:健康管理系统}")
    private String appName;

    /**
     * 发送慢病建档通知
     *
     * @param patientId      患者ID
     * @param patientName    患者姓名
     * @param diseaseType    慢病类型
     * @param diseaseName    疾病名称
     * @param assignedDoctor 分配的医生
     */
    public void sendChronicDiseaseProfileNotification(
            Long patientId,
            String patientName,
            String diseaseType,
            String diseaseName,
            String assignedDoctor) {

        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "CHRONIC_DISEASE_PROFILE");
            notification.put("timestamp", LocalDateTime.now().toString());
            notification.put("source", appName);

            Map<String, Object> data = new HashMap<>();
            data.put("patientId", patientId);
            data.put("patientName", patientName);
            data.put("diseaseType", diseaseType);
            data.put("diseaseName", diseaseName);
            data.put("assignedDoctor", assignedDoctor);
            data.put("message", buildNotificationMessage(diseaseName, assignedDoctor));

            notification.put("data", data);

            String notificationJson = convertToJson(notification);
            kafkaTemplate.send(notificationTopic, String.valueOf(patientId), notificationJson);

            log.info("发送慢病建档通知: patientId={}, diseaseType={}", patientId, diseaseType);

        } catch (Exception e) {
            log.error("发送慢病建档通知失败: patientId={}", patientId, e);
        }
    }

    /**
     * 发送随访任务提醒
     *
     * @param patientId   患者ID
     * @param patientName 患者姓名
     * @param taskName    任务名称
     * @param taskDate    任务日期
     */
    public void sendFollowUpReminder(
            Long patientId,
            String patientName,
            String taskName,
            String taskDate) {

        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "FOLLOW_UP_REMINDER");
            notification.put("timestamp", LocalDateTime.now().toString());
            notification.put("source", appName);

            Map<String, Object> data = new HashMap<>();
            data.put("patientId", patientId);
            data.put("patientName", patientName);
            data.put("taskName", taskName);
            data.put("taskDate", taskDate);
            data.put("message", buildFollowUpReminderMessage(taskName, taskDate));

            notification.put("data", data);

            String notificationJson = convertToJson(notification);
            kafkaTemplate.send(notificationTopic, String.valueOf(patientId), notificationJson);

            log.info("发送随访提醒: patientId={}, taskName={}", patientId, taskName);

        } catch (Exception e) {
            log.error("发送随访提醒失败: patientId={}", patientId, e);
        }
    }

    /**
     * 发送医生分配通知
     *
     * @param patientId   患者ID
     * @param doctorName  医生姓名
     * @param department  科室
     */
    public void sendDoctorAssignmentNotification(
            Long patientId,
            String doctorName,
            String department) {

        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "DOCTOR_ASSIGNMENT");
            notification.put("timestamp", LocalDateTime.now().toString());
            notification.put("source", appName);

            Map<String, Object> data = new HashMap<>();
            data.put("patientId", patientId);
            data.put("doctorName", doctorName);
            data.put("department", department);
            data.put("message", buildDoctorAssignmentMessage(doctorName, department));

            notification.put("data", data);

            String notificationJson = convertToJson(notification);
            kafkaTemplate.send(notificationTopic, String.valueOf(patientId), notificationJson);

            log.info("发送医生分配通知: patientId={}, doctorName={}", patientId, doctorName);

        } catch (Exception e) {
            log.error("发送医生分配通知失败: patientId={}", patientId, e);
        }
    }

    /**
     * 构建建档通知消息
     */
    private String buildNotificationMessage(String diseaseName, String doctor) {
        return String.format("您好！您已被纳入%s慢病管理，责任医生：%s。我们将为您提供专业的健康管理服务。",
                diseaseName, doctor);
    }

    /**
     * 构建随访提醒消息
     */
    private String buildFollowUpReminderMessage(String taskName, String taskDate) {
        return String.format("您好！您有%s待完成，预约时间：%s。请按时完成随访任务。",
                taskName, taskDate);
    }

    /**
     * 构建医生分配消息
     */
    private String buildDoctorAssignmentMessage(String doctorName, String department) {
        return String.format("您的健康责任医生已分配为：%s（%s）。",
                doctorName, department);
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
     * 发送短信通知（集成短信服务）
     *
     * @param phoneNumber 手机号
     * @param message     消息内容
     */
    public void sendSmsNotification(String phoneNumber, String message) {
        // TODO: 集成短信服务
        log.info("发送短信通知: phoneNumber={}, message={}", phoneNumber, message);
    }

    /**
     * 发送APP推送通知
     *
     * @param userId 用户ID
     * @param title  标题
     * @param body   内容
     */
    public void sendAppPushNotification(Long userId, String title, String body) {
        // TODO: 集成APP推送服务
        log.info("发送APP推送: userId={}, title={}, body={}", userId, title, body);
    }
}
