package com.health.support.audit.repository;

import com.health.support.audit.entity.ConfigChangeLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 配置变更日志 Repository
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
@Repository
public interface ConfigChangeLogRepository extends JpaRepository<ConfigChangeLog, Long> {

    /**
     * 根据模块查询
     *
     * @param module   模块
     * @param pageable 分页参数
     * @return 日志列表
     */
    Page<ConfigChangeLog> findByModuleOrderByOperatedAtDesc(String module, Pageable pageable);

    /**
     * 根据实体类型和ID查询
     *
     * @param entityType 实体类型
     * @param entityId   实体ID
     * @param pageable   分页参数
     * @return 日志列表
     */
    Page<ConfigChangeLog> findByEntityTypeAndEntityIdOrderByOperatedAtDesc(String entityType, String entityId, Pageable pageable);

    /**
     * 根据操作人查询
     *
     * @param operator 操作人
     * @param pageable 分页参数
     * @return 日志列表
     */
    Page<ConfigChangeLog> findByOperatorOrderByOperatedAtDesc(String operator, Pageable pageable);

    /**
     * 根据时间范围查询
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param pageable  分页参数
     * @return 日志列表
     */
    Page<ConfigChangeLog> findByOperatedAtBetweenOrderByOperatedAtDesc(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * 多条件查询
     *
     * @param module     模块(可选)
     * @param entityType 实体类型(可选)
     * @param operator   操作人(可选)
     * @param startTime  开始时间(可选)
     * @param endTime    结束时间(可选)
     * @param pageable   分页参数
     * @return 日志列表
     */
    @Query("SELECT l FROM ConfigChangeLog l WHERE " +
           "(:module IS NULL OR l.module = :module) AND " +
           "(:entityType IS NULL OR l.entityType = :entityType) AND " +
           "(:operator IS NULL OR l.operator LIKE CONCAT('%', :operator, '%')) AND " +
           "(:startTime IS NULL OR l.operatedAt >= :startTime) AND " +
           "(:endTime IS NULL OR l.operatedAt <= :endTime) " +
           "ORDER BY l.operatedAt DESC")
    Page<ConfigChangeLog> findByConditions(
            @Param("module") String module,
            @Param("entityType") String entityType,
            @Param("operator") String operator,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    /**
     * 查询最近的变更日志
     *
     * @param pageable 分页参数
     * @return 日志列表
     */
    @Query("SELECT l FROM ConfigChangeLog l ORDER BY l.operatedAt DESC")
    Page<ConfigChangeLog> findRecentLogs(Pageable pageable);

    /**
     * 统计模块操作次数
     *
     * @param module 模块
     * @return 操作次数
     */
    long countByModule(String module);

    /**
     * 统计某个时间段内的操作次数
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 操作次数
     */
    long countByOperatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
}
