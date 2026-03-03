package com.health.alert.workflow;

import com.health.alert.entity.Alert;
import com.health.alert.entity.AlertHandling;
import com.health.alert.repository.AlertHandlingRepository;
import com.health.alert.repository.AlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 预警处理工作流
 * 支持处理建议生成和记录
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlertHandlingWorkflow {

    private final AlertRepository alertRepository;
    private final AlertHandlingRepository alertHandlingRepository;

    /**
     * 自动生成处理建议
     *
     * @param alert 预警信息
     * @return 处理建议
     */
    public String generateHandlingSuggestion(Alert alert) {
        if (alert == null) {
            return "";
        }

        return switch (alert.getAlertType()) {
            case "LAB_ABNORMAL" -> generateLabAlertSuggestion(alert);
            case "VITAL_ABNORMAL" -> generateVitalAlertSuggestion(alert);
            case "MEDICATION_MISSED" -> generateMedicationAlertSuggestion(alert);
            case "FOLLOW_UP_MISSED" -> generateFollowUpAlertSuggestion(alert);
            default -> generateDefaultSuggestion(alert);
        };
    }

    /**
     * 生成检验异常建议
     */
    private String generateLabAlertSuggestion(Alert alert) {
        StringBuilder suggestion = new StringBuilder();

        if ("red".equals(alert.getAlertLevel())) {
            suggestion.append("1. 立即通知患者就医\n");
            suggestion.append("2. 联系责任医生进行评估\n");
            suggestion.append("3. 做好抢救准备\n");
        } else if ("orange".equals(alert.getAlertLevel())) {
            suggestion.append("1. 建议患者24小时内就医\n");
            suggestion.append("2. 调整用药方案\n");
            suggestion.append("3. 加强监测频率\n");
        } else if ("yellow".equals(alert.getAlertLevel())) {
            suggestion.append("1. 建议患者调整生活方式\n");
            suggestion.append("2. 按时服药，定期复查\n");
            suggestion.append("3. 注意观察症状变化\n");
        }

        return suggestion.toString();
    }

    /**
     * 生成生命体征异常建议
     */
    private String generateVitalAlertSuggestion(Alert alert) {
        return "1. 立即重新测量\n2. 休息并观察\n3. 如持续异常请就医";
    }

    /**
     * 生成漏服药物建议
     */
    private String generateMedicationAlertSuggestion(Alert alert) {
        return "1. 确认是否需要补服\n2. 联系医生指导\n3. 设置用药提醒";
    }

    /**
     * 生成漏访建议
     */
    private String generateFollowUpAlertSuggestion(Alert alert) {
        return "1. 联系患者确认情况\n2. 重新预约随访时间\n3. 评估是否需要调整方案";
    }

    /**
     * 生成默认建议
     */
    private String generateDefaultSuggestion(Alert alert) {
        return "请关注预警信息，必要时及时就医。";
    }

    /**
     * 创建预警处理记录
     *
     * @param alertId    预警ID
     * @param handlerId  处理人ID
     * @param action     处理动作
     * @param notes      处理备注
     * @return 处理记录ID
     */
    @Transactional
    public Long createHandlingRecord(Long alertId, Long handlerId,
                                     String action, String notes) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("预警不存在: " + alertId));

        AlertHandling handling = new AlertHandling();
        handling.setAlertId(alertId);
        handling.setHandlerId(handlerId);
        handling.setAction(action);
        handling.setNotes(notes);
        handling.setHandlingTime(LocalDateTime.now());
        handling.setCreatedTime(LocalDateTime.now());

        AlertHandling saved = alertHandlingRepository.save(handling);

        // 更新预警状态
        alert.setStatus("handled");
        alert.setHandledTime(LocalDateTime.now());
        alert.setHandledBy(handlerId);
        alertRepository.save(alert);

        log.info("创建预警处理记录: alertId={}, handlingId={}", alertId, saved.getId());

        return saved.getId();
    }

    /**
     * 自动处理预警
     *
     * @param alertId 预警ID
     * @return 处理记录ID
     */
    @Transactional
    public Long autoHandleAlert(Long alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("预警不存在: " + alertId));

        String suggestion = generateHandlingSuggestion(alert);

        // 对于低级别预警，可以自动处理
        if ("yellow".equals(alert.getAlertLevel())) {
            AlertHandling handling = new AlertHandling();
            handling.setAlertId(alertId);
            handling.setHandlerId(-1L); // 系统自动处理
            handling.setAction("AUTO_HANDLE");
            handling.setNotes("系统自动处理，建议：" + suggestion);
            handling.setHandlingTime(LocalDateTime.now());
            handling.setCreatedTime(LocalDateTime.now());

            AlertHandling saved = alertHandlingRepository.save(handling);

            alert.setStatus("auto_handled");
            alert.setHandledTime(LocalDateTime.now());
            alertRepository.save(alert);

            log.info("自动处理预警: alertId={}", alertId);
            return saved.getId();
        }

        return null;
    }

    /**
     * 转发预警
     *
     * @param alertId   预警ID
     * @param targetId  目标处理人ID
     * @param reason    转发原因
     */
    @Transactional
    public void forwardAlert(Long alertId, Long targetId, String reason) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("预警不存在: " + alertId));

        alert.setAssignedTo(targetId);
        alert.setForwardReason(reason);
        alert.setForwardTime(LocalDateTime.now());
        alertRepository.save(alert);

        log.info("转发预警: alertId={}, targetId={}, reason={}", alertId, targetId, reason);
    }

    /**
     * 关闭预警
     *
     * @param alertId 预警ID
     * @param reason  关闭原因
     */
    @Transactional
    public void closeAlert(Long alertId, String reason) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("预警不存在: " + alertId));

        alert.setStatus("closed");
        alert.setCloseReason(reason);
        alert.setClosedTime(LocalDateTime.now());
        alertRepository.save(alert);

        log.info("关闭预警: alertId={}, reason={}", alertId, reason);
    }

    /**
     * 获取预警处理统计
     *
     * @return 统计信息
     */
    public Map<String, Object> getHandlingStats() {
        Map<String, Object> stats = new HashMap<>();

        long total = alertRepository.count();
        long pending = alertRepository.countByStatus("pending");
        long handled = alertRepository.countByStatus("handled");
        long autoHandled = alertRepository.countByStatus("auto_handled");
        long closed = alertRepository.countByStatus("closed");

        stats.put("total", total);
        stats.put("pending", pending);
        stats.put("handled", handled);
        stats.put("autoHandled", autoHandled);
        stats.put("closed", closed);
        stats.put("handlingRate", total > 0 ? (handled + autoHandled) * 100.0 / total : 0);

        return stats;
    }
}
