package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrSyncLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * CDR同步日志Repository
 */
@Repository
public interface CdrSyncLogRepository extends JpaRepository<CdrSyncLog, Long> {

    /**
     * 根据数据类型查询同步日志（按创建时间倒序）
     *
     * @param dataType  数据类型
     * @param pageable 分页参数
     * @return 同步日志分页
     */
    Page<CdrSyncLog> findByDataTypeOrderByCreatedTimeDesc(String dataType, Pageable pageable);

    /**
     * 根据状态查询同步日志
     *
     * @param status   状态
     * @param pageable 分页参数
     * @return 同步日志分页
     */
    Page<CdrSyncLog> findByStatusOrderByCreatedTimeDesc(String status, Pageable pageable);

    /**
     * 根据数据类型和状态查询最后一次成功同步
     *
     * @param dataType 数据类型
     * @param status   状态
     * @return 同步日志
     */
    Optional<CdrSyncLog> findFirstByDataTypeAndStatusOrderByEndTimeDesc(String dataType, String status);

    /**
     * 查询最近N条同步日志
     *
     * @param dataType 数据类型
     * @return 同步日志列表
     */
    List<CdrSyncLog> findTop100ByDataTypeOrderByCreatedTimeDesc(String dataType);

    /**
     * 查询运行中的同步任务
     *
     * @param dataType 数据类型
     * @return 同步日志列表
     */
    List<CdrSyncLog> findByDataTypeAndStatus(String dataType, String status);

    /**
     * 查询指定时间范围内的同步日志
     *
     * @param dataType 数据类型
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 同步日志列表
     */
    List<CdrSyncLog> findByDataTypeAndCreatedTimeBetween(String dataType, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 统计同步成功率
     *
     * @param dataType 数据类型
     * @return 成功率统计
     */
    @Query("SELECT COUNT(s) FROM CdrSyncLog s WHERE s.dataType = :dataType AND s.createdTime >= :since")
    Long countByDataTypeSince(@Param("dataType") String dataType, @Param("since") LocalDateTime since);

    /**
     * 统计成功次数
     *
     * @param dataType 数据类型
     * @param since    统计起始时间
     * @return 成功次数
     */
    @Query("SELECT COUNT(s) FROM CdrSyncLog s WHERE s.dataType = :dataType AND s.status = 'success' AND s.createdTime >= :since")
    Long countSuccessByDataTypeSince(@Param("dataType") String dataType, @Param("since") LocalDateTime since);

    /**
     * 删除指定时间之前的日志
     *
     * @param before 时间点
     * @return 删除数量
     */
    Long deleteByCreatedTimeBefore(LocalDateTime before);

    /**
     * 根据状态查询最后一次同步
     *
     * @param status 状态
     * @return 同步日志
     */
    Optional<CdrSyncLog> findFirstByStatusOrderByEndTimeDesc(String status);

    /**
     * 统计指定时间之后的日志数量
     *
     * @param after 时间点
     * @return 数量
     */
    int countByCreatedTimeAfter(LocalDateTime after);

    List<CdrSyncLog> findByCreatedTimeAfter(LocalDateTime after);

    /**
     * 查询最近N条同步日志
     *
     * @param pageable 分页参数
     * @return 同步日志列表
     */
    @Query("SELECT s FROM CdrSyncLog s ORDER BY s.createdTime DESC LIMIT :limit")
    List<CdrSyncLog> findTopNByOrderByCreatedTimeDesc(@Param("limit") int limit);

    /**
     * 查询所有同步日志（按创建时间倒序）
     *
     * @param pageable 分页参数
     * @return 同步日志分页
     */
    Page<CdrSyncLog> findAllByOrderByCreatedTimeDesc(Pageable pageable);
}
