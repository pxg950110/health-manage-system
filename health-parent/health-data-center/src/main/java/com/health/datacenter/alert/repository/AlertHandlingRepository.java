package com.health.datacenter.alert.repository;

import com.health.datacenter.alert.entity.AlertHandling;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预警处理记录Repository
 */
@Repository
public interface AlertHandlingRepository extends JpaRepository<AlertHandling, Long> {

    /**
     * 根据预警ID查询处理记录
     */
    List<AlertHandling> findByAlertIdOrderByHandlingTimeDesc(Long alertId);

    /**
     * 根据预警ID分页查询处理记录
     */
    Page<AlertHandling> findByAlertId(Long alertId, Pageable pageable);

    /**
     * 根据处理人ID查询处理记录
     */
    List<AlertHandling> findByHandledByOrderByHandlingTimeDesc(Long handledBy);

    /**
     * 统计预警的处理记录数量
     */
    Long countByAlertId(Long alertId);

    /**
     * 查询指定时间范围的处理记录
     */
    List<AlertHandling> findByHandlingTimeBetween(LocalDateTime start, LocalDateTime end);

    /**
     * 查询待跟进的处理记录
     */
    @Query("SELECT ah FROM AlertHandling ah WHERE ah.nextFollowUp IS NOT NULL " +
            "AND ah.nextFollowUp <= :deadline " +
            "AND ah.nextFollowUp > :since")
    List<AlertHandling> findPendingFollowUps(
            @Param("deadline") LocalDateTime deadline,
            @Param("since") LocalDateTime since
    );

    /**
     * 查询最新的处理记录
     */
    @Query("SELECT ah FROM AlertHandling ah WHERE ah.alertId IN :alertIds " +
            "ORDER BY ah.handlingTime DESC")
    List<AlertHandling> findLatestByAlertIds(@Param("alertIds") List<Long> alertId, Pageable pageable);

    /**
     * 统计处理人处理的记录数量
     */
    @Query("SELECT ah.handledBy, COUNT(ah) FROM AlertHandling ah GROUP BY ah.handledBy")
    List<Object[]> countByHandledBy();
}
