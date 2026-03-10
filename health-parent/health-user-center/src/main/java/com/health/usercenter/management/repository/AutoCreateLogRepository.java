package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.AutoCreateLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 慢病自动建档日志数据访问接口
 * <p>
 * 提供建档日志的CRUD操作和复杂查询功能
 * </p>
 *
 * @author Health Management System
 * @since 1.0.0
 */
@Repository
public interface AutoCreateLogRepository extends JpaRepository<AutoCreateLog, Long>, JpaSpecificationExecutor<AutoCreateLog> {

    /**
     * 根据患者ID查询建档日志
     *
     * @param patientId 患者ID
     * @return 建档日志列表
     */
    List<AutoCreateLog> findByPatientId(Long patientId);

    /**
     * 根据患者ID分页查询建档日志
     *
     * @param patientId 患者ID
     * @param pageable  分页参数
     * @return 建档日志分页结果
     */
    Page<AutoCreateLog> findByPatientId(Long patientId, Pageable pageable);

    /**
     * 根据诊断ID查询建档日志
     *
     * @param diagnosisId 诊断ID
     * @return 建档日志列表
     */
    List<AutoCreateLog> findByDiagnosisId(Long diagnosisId);

    /**
     * 根据状态查询建档日志
     *
     * @param status    建档状态
     * @param pageable  分页参数
     * @return 建档日志分页结果
     */
    Page<AutoCreateLog> findByStatus(String status, Pageable pageable);

    /**
     * 根据触发源查询建档日志
     *
     * @param source    触发源
     * @param pageable  分页参数
     * @return 建档日志分页结果
     */
    Page<AutoCreateLog> findBySource(String source, Pageable pageable);

    /**
     * 根据患者ID和状态查询建档日志
     *
     * @param patientId 患者ID
     * @param status    建档状态
     * @return 建档日志列表
     */
    List<AutoCreateLog> findByPatientIdAndStatus(Long patientId, String status);

    /**
     * 查询指定时间范围内的建档日志
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param pageable  分页参数
     * @return 建档日志分页结果
     */
    Page<AutoCreateLog> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * 查询待处理的建档日志
     *
     * @return 待处理日志列表
     */
    @Query("SELECT l FROM AutoCreateLog l WHERE l.status = 'PENDING' ORDER BY l.createdAt ASC")
    List<AutoCreateLog> findPendingLogs();

    /**
     * 查询失败的建档日志
     *
     * @param pageable 分页参数
     * @return 失败日志分页结果
     */
    @Query("SELECT l FROM AutoCreateLog l WHERE l.status = 'FAILED' ORDER BY l.createdAt DESC")
    Page<AutoCreateLog> findFailedLogs(Pageable pageable);

    /**
     * 检查指定诊断是否已创建建档日志
     *
     * @param diagnosisId 诊断ID
     * @return 是否存在
     */
    @Query("SELECT CASE WHEN COUNT(l) > 0 THEN true ELSE false END FROM AutoCreateLog l WHERE l.diagnosisId = :diagnosisId")
    boolean existsByDiagnosisId(@Param("diagnosisId") Long diagnosisId);

    /**
     * 检查指定患者和诊断编码是否已成功建档
     *
     * @param patientId     患者ID
     * @param diagnosisCode 诊断编码
     * @return 是否存在
     */
    @Query("SELECT CASE WHEN COUNT(l) > 0 THEN true ELSE false END FROM AutoCreateLog l " +
           "WHERE l.patientId = :patientId AND l.diagnosisCode = :diagnosisCode AND l.status = 'SUCCESS'")
    boolean existsSuccessfulRecord(@Param("patientId") Long patientId, @Param("diagnosisCode") String diagnosisCode);

    /**
     * 统计指定状态的数量
     *
     * @param status 建档状态
     * @return 数量
     */
    long countByStatus(String status);

    /**
     * 统计指定触发源的数量
     *
     * @param source 触发源
     * @return 数量
     */
    long countBySource(String source);

    /**
     * 统计指定时间范围内的建档成功数量
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 成功数量
     */
    @Query("SELECT COUNT(l) FROM AutoCreateLog l WHERE l.status = 'SUCCESS' " +
           "AND l.createdAt BETWEEN :startTime AND :endTime")
    long countSuccessfulBetween(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 统计指定时间范围内的建档失败数量
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 失败数量
     */
    @Query("SELECT COUNT(l) FROM AutoCreateLog l WHERE l.status = 'FAILED' " +
           "AND l.createdAt BETWEEN :startTime AND :endTime")
    long countFailedBetween(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 查询最近的成功建档日志
     *
     * @param pageable 分页参数
     * @return 成功日志分页结果
     */
    @Query("SELECT l FROM AutoCreateLog l WHERE l.status = 'SUCCESS' ORDER BY l.createdAt DESC")
    Page<AutoCreateLog> findRecentSuccessfulLogs(Pageable pageable);

    /**
     * 删除指定日期之前的日志
     *
     * @param beforeDate 日期
     * @return 删除数量
     */
    @Query("DELETE FROM AutoCreateLog l WHERE l.createdAt < :beforeDate")
    int deleteOldLogs(@Param("beforeDate") LocalDateTime beforeDate);

    /**
     * 查询指定患者的建档统计
     *
     * @param patientId 患者ID
     * @return 统计结果：[成功数, 失败数, 已存在数, 跳过数]
     */
    @Query("SELECT l.status, COUNT(l) FROM AutoCreateLog l WHERE l.patientId = :patientId GROUP BY l.status")
    List<Object[]> countByPatientIdGroupByStatus(@Param("patientId") Long patientId);
}

