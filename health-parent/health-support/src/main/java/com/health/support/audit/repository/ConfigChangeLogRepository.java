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
 */
@Repository
public interface ConfigChangeLogRepository extends JpaRepository<ConfigChangeLog, Long> {

    /**
     * 按模块查询
     */
    Page<ConfigChangeLog> findByModule(String module, Pageable pageable);

    /**
     * 按实体类型和ID查询
     */
    List<ConfigChangeLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(String entityType, String entityId);

    /**
     * 按操作人查询
     */
    Page<ConfigChangeLog> findByOperatorId(Long operatorId, Pageable pageable);

    /**
     * 按时间范围查询
     */
    @Query("SELECT l FROM ConfigChangeLog l WHERE l.createdAt BETWEEN :start AND :end ORDER BY l.createdAt DESC")
    List<ConfigChangeLog> findByCreatedAtBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /**
     * 多条件查询
     */
    @Query("SELECT l FROM ConfigChangeLog l WHERE " +
           "(:module IS NULL OR l.module = :module) AND " +
           "(:entityType IS NULL OR l.entityType = :entityType) AND " +
           "(:action IS NULL OR l.action = :action) AND " +
           "(:operatorId IS NULL OR l.operatorId = :operatorId) AND " +
           "(:startTime IS NULL OR l.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR l.createdAt <= :endTime)")
    Page<ConfigChangeLog> search(
        @Param("module") String module,
        @Param("entityType") String entityType,
        @Param("action") String action,
        @Param("operatorId") Long operatorId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        Pageable pageable
    );
}
