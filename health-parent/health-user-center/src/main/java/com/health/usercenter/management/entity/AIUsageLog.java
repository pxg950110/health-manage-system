package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI使用日志实体
 */
@Entity
@Table(name = "ai_usage_log")
public class AIUsageLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "session_id", length = 100)
    private String sessionId;

    @Column(name = "request_type", length = 50)
    private String requestType;

    @Column(name = "request_content", columnDefinition = "TEXT")
    private String requestContent;

    @Column(name = "response_content", columnDefinition = "TEXT")
    private String responseContent;

    @Column(name = "model_used", length = 50)
    private String modelUsed;

    @Column(name = "tokens_used")
    private Integer tokensUsed;

    @Column(name = "cost", precision = 10, scale = 6)
    private BigDecimal cost;

    @Column(name = "status", length = 20)
    private String status;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Constructors
    public AIUsageLog() {
        this.createdAt = LocalDateTime.now();
    }

    public AIUsageLog(Long userId, String sessionId, String requestType, String requestContent) {
        this();
        this.userId = userId;
        this.sessionId = sessionId;
        this.requestType = requestType;
        this.requestContent = requestContent;
    }

    // Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private AIUsageLog log = new AIUsageLog();

        public Builder userId(Long userId) {
            log.userId = userId;
            return this;
        }

        public Builder sessionId(String sessionId) {
            log.sessionId = sessionId;
            return this;
        }

        public Builder requestType(String requestType) {
            log.requestType = requestType;
            return this;
        }

        public Builder requestContent(String requestContent) {
            log.requestContent = requestContent;
            return this;
        }

        public Builder responseContent(String responseContent) {
            log.responseContent = responseContent;
            return this;
        }

        public Builder modelUsed(String modelUsed) {
            log.modelUsed = modelUsed;
            return this;
        }

        public Builder tokensUsed(Integer tokensUsed) {
            log.tokensUsed = tokensUsed;
            return this;
        }

        public Builder cost(BigDecimal cost) {
            log.cost = cost;
            return this;
        }

        public Builder status(String status) {
            log.status = status;
            return this;
        }

        public Builder errorMessage(String errorMessage) {
            log.errorMessage = errorMessage;
            return this;
        }

        public Builder durationMs(Long durationMs) {
            log.durationMs = durationMs;
            return this;
        }

        public AIUsageLog build() {
            return log;
        }
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getRequestType() {
        return requestType;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public String getRequestContent() {
        return requestContent;
    }

    public void setRequestContent(String requestContent) {
        this.requestContent = requestContent;
    }

    public String getResponseContent() {
        return responseContent;
    }

    public void setResponseContent(String responseContent) {
        this.responseContent = responseContent;
    }

    public String getModelUsed() {
        return modelUsed;
    }

    public void setModelUsed(String modelUsed) {
        this.modelUsed = modelUsed;
    }

    public Integer getTokensUsed() {
        return tokensUsed;
    }

    public void setTokensUsed(Integer tokensUsed) {
        this.tokensUsed = tokensUsed;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(Long durationMs) {
        this.durationMs = durationMs;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

