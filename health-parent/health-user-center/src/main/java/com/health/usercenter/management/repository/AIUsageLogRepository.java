package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.AIUsageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI使用日志Repository
 */
@Repository
public interface AIUsageLogRepository extends JpaRepository<AIUsageLog, Long> {

    /**
     * 根据用户ID查询日志
     */
    List<AIUsageLog> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * 根据会话ID查询日志
     */
    List<AIUsageLog> findBySessionIdOrderByCreatedAtDesc(String sessionId);

    /**
     * 根据请求类型查询日志
     */
    List<AIUsageLog> findByRequestTypeOrderByCreatedAtDesc(String requestType);

    /**
     * 查询指定时间范围内的日志
     */
    List<AIUsageLog> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);

    /**
     * 统计用户的AI调用次数
     */
    @Query("SELECT COUNT(a) FROM AIUsageLog a WHERE a.userId = :userId")
    Long countByUserId(@Param("userId") Long userId);

    /**
     * 统计指定请求类型的调用次数
     */
    @Query("SELECT COUNT(a) FROM AIUsageLog a WHERE a.requestType = :requestType")
    Long countByRequestType(@Param("requestType") String requestType);

    /**
     * 统计总token使用量
     */
    @Query("SELECT COALESCE(SUM(a.tokensUsed), 0) FROM AIUsageLog a WHERE a.status = 'success'")
    Long sumTotalTokens();

    /**
     * 统计用户的token使用量
     */
    @Query("SELECT COALESCE(SUM(a.tokensUsed), 0) FROM AIUsageLog a WHERE a.userId = :userId AND a.status = 'success'")
    Long sumTokensByUserId(@Param("userId") Long userId);

    /**
     * 查询最近的失败记录
     */
    List<AIUsageLog> findTop10ByStatusOrderByCreatedAtDesc(String status);

    /**
     * 统计总成本
     */
    @Query("SELECT COALESCE(SUM(a.cost), 0) FROM AIUsageLog a WHERE a.status = 'success'")
    java.math.BigDecimal sumTotalCost();
}

