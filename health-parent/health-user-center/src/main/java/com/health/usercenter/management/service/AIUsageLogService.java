package com.health.usercenter.management.service;

import com.health.usercenter.management.entity.AIUsageLog;
import com.health.usercenter.management.repository.AIUsageLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * AI使用日志服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AIUsageLogService {

    private final AIUsageLogRepository aiUsageLogRepository;

    /**
     * 记录AI使用日志（异步）
     */
    @Async
    @Transactional
    public void logAsync(AIUsageLog usageLog) {
        try {
            aiUsageLogRepository.save(usageLog);
        } catch (Exception e) {
            log.error("保存AI使用日志失败: {}", e.getMessage());
        }
    }

    /**
     * 记录AI使用日志（同步）
     */
    @Transactional
    public AIUsageLog log(AIUsageLog usageLog) {
        return aiUsageLogRepository.save(usageLog);
    }

    /**
     * 记录成功的AI调用
     */
    @Async
    @Transactional
    public void logSuccess(String requestType, String requestContent, String responseContent,
                          String modelUsed, Integer tokensUsed, Long durationMs,
                          Long userId, String sessionId) {
        AIUsageLog usageLog = AIUsageLog.builder()
                .requestType(requestType)
                .requestContent(requestContent)
                .responseContent(responseContent)
                .modelUsed(modelUsed)
                .tokensUsed(tokensUsed)
                .status("success")
                .durationMs(durationMs)
                .userId(userId)
                .sessionId(sessionId)
                .build();
        logAsync(usageLog);
    }

    /**
     * 记录失败的AI调用
     */
    @Async
    @Transactional
    public void logFailure(String requestType, String requestContent, String errorMessage,
                          Long durationMs, Long userId, String sessionId) {
        AIUsageLog usageLog = AIUsageLog.builder()
                .requestType(requestType)
                .requestContent(requestContent)
                .status("failed")
                .errorMessage(errorMessage)
                .durationMs(durationMs)
                .userId(userId)
                .sessionId(sessionId)
                .build();
        logAsync(usageLog);
    }

    /**
     * 获取用户的使用日志
     */
    public List<AIUsageLog> getUserLogs(Long userId) {
        return aiUsageLogRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * 获取会话的使用日志
     */
    public List<AIUsageLog> getSessionLogs(String sessionId) {
        return aiUsageLogRepository.findBySessionIdOrderByCreatedAtDesc(sessionId);
    }

    /**
     * 获取使用统计
     */
    public UsageStatistics getStatistics(Long userId) {
        Long totalCalls = userId != null
                ? aiUsageLogRepository.countByUserId(userId)
                : aiUsageLogRepository.count();
        Long totalTokens = userId != null
                ? aiUsageLogRepository.sumTokensByUserId(userId)
                : aiUsageLogRepository.sumTotalTokens();
        BigDecimal totalCost = userId != null
                ? BigDecimal.ZERO
                : aiUsageLogRepository.sumTotalCost();

        return new UsageStatistics(totalCalls, totalTokens != null ? totalTokens : 0L, totalCost);
    }

    /**
     * 获取指定时间范围内的日志
     */
    public List<AIUsageLog> getLogsBetween(LocalDateTime start, LocalDateTime end) {
        return aiUsageLogRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(start, end);
    }

    /**
     * 获取最近的失败记录
     */
    public List<AIUsageLog> getRecentFailures() {
        return aiUsageLogRepository.findTop10ByStatusOrderByCreatedAtDesc("failed");
    }

    /**
     * 使用统计DTO
     */
    public record UsageStatistics(
            Long totalCalls,
            Long totalTokens,
            BigDecimal totalCost
    ) {}
}

