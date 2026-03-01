package com.health.alert.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预警处理记录实体类
 */
@Data
@Entity
@Table(name = "alert_handlings", indexes = {
        @Index(name = "idx_alert_id", columnList = "alert_id"),
        @Index(name = "idx_handled_by", columnList = "handled_by"),
        @Index(name = "idx_handling_time", columnList = "handling_time")
})
public class AlertHandling {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 预警ID
     */
    @Column(name = "alert_id", nullable = false)
    private Long alertId;

    /**
     * 处理人ID
     */
    @Column(name = "handled_by", nullable = false)
    private Long handledBy;

    /**
     * 处理人姓名
     */
    @Column(name = "handler_name", length = 100)
    private String handlerName;

    /**
     * 处理类型: CONTACT(联系患者), ADVICE(建议), IGNORE(忽略),
     * ESCALATE(升级), RESOLVED(已解决)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "handling_type", nullable = false, length = 50)
    private HandlingType handlingType;

    /**
     * 处理内容
     */
    @Column(name = "handling_content", columnDefinition = "TEXT")
    private String handlingContent;

    /**
     * 处理结果说明
     */
    @Column(name = "result_notes", columnDefinition = "TEXT")
    private String resultNotes;

    /**
     * 预警状态变更: 从 -> 到
     */
    @Column(name = "status_from", length = 20)
    private String statusFrom;

    @Column(name = "status_to", length = 20)
    private String statusTo;

    /**
     * 是否已联系患者
     */
    @Column(name = "is_patient_contacted")
    private Boolean isPatientContacted;

    /**
     * 患者响应
     */
    @Column(name = "patient_response", columnDefinition = "TEXT")
    private String patientResponse;

    /**
     * 下次跟进时间
     */
    @Column(name = "next_follow_up")
    private LocalDateTime nextFollowUp;

    /**
     * 处理时间
     */
    @Column(name = "handling_time", nullable = false)
    private LocalDateTime handlingTime;

    @PrePersist
    protected void onCreate() {
        handlingTime = LocalDateTime.now();
    }

    /**
     * 处理类型枚举
     */
    public enum HandlingType {
        CONTACT,    // 联系患者
        ADVICE,     // 给出建议
        IGNORE,     // 忽略预警
        ESCALATE,   // 升级处理
        RESOLVED,   // 标记已解决
        MONITOR     // 继续观察
    }
}
