package com.health.datacenter.alert.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * 预警处理记录实体类
 */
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

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAlertId() {
        return alertId;
    }

    public void setAlertId(Long alertId) {
        this.alertId = alertId;
    }

    public Long getHandledBy() {
        return handledBy;
    }

    public void setHandledBy(Long handledBy) {
        this.handledBy = handledBy;
    }

    public String getHandlerName() {
        return handlerName;
    }

    public void setHandlerName(String handlerName) {
        this.handlerName = handlerName;
    }

    public HandlingType getHandlingType() {
        return handlingType;
    }

    public void setHandlingType(HandlingType handlingType) {
        this.handlingType = handlingType;
    }

    public String getHandlingContent() {
        return handlingContent;
    }

    public void setHandlingContent(String handlingContent) {
        this.handlingContent = handlingContent;
    }

    public String getResultNotes() {
        return resultNotes;
    }

    public void setResultNotes(String resultNotes) {
        this.resultNotes = resultNotes;
    }

    public String getStatusFrom() {
        return statusFrom;
    }

    public void setStatusFrom(String statusFrom) {
        this.statusFrom = statusFrom;
    }

    public String getStatusTo() {
        return statusTo;
    }

    public void setStatusTo(String statusTo) {
        this.statusTo = statusTo;
    }

    public Boolean getIsPatientContacted() {
        return isPatientContacted;
    }

    public void setIsPatientContacted(Boolean isPatientContacted) {
        this.isPatientContacted = isPatientContacted;
    }

    public String getPatientResponse() {
        return patientResponse;
    }

    public void setPatientResponse(String patientResponse) {
        this.patientResponse = patientResponse;
    }

    public LocalDateTime getNextFollowUp() {
        return nextFollowUp;
    }

    public void setNextFollowUp(LocalDateTime nextFollowUp) {
        this.nextFollowUp = nextFollowUp;
    }

    public LocalDateTime getHandlingTime() {
        return handlingTime;
    }

    public void setHandlingTime(LocalDateTime handlingTime) {
        this.handlingTime = handlingTime;
    }

    // 别名方法，用于兼容旧代码
    public Long getHandlerId() {
        return handledBy;
    }

    public void setHandlerId(Long handlerId) {
        this.handledBy = handlerId;
    }

    public String getAction() {
        return handlingType != null ? handlingType.name() : null;
    }

    public void setAction(String action) {
        if (action != null) {
            this.handlingType = HandlingType.valueOf(action);
        }
    }

    public String getNotes() {
        return resultNotes;
    }

    public void setNotes(String notes) {
        this.resultNotes = notes;
    }

    public LocalDateTime getCreatedTime() {
        return handlingTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.handlingTime = createdTime;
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
