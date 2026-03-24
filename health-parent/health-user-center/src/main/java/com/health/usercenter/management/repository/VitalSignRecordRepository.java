package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.VitalSignRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 生命体征记录Repository
 */
@Repository
public interface VitalSignRecordRepository extends JpaRepository<VitalSignRecord, Long> {

    /**
     * 根据患者ID查询，按记录时间降序
     */
    Page<VitalSignRecord> findByPatientIdOrderByRecordDateDesc(Long patientId, Pageable pageable);

    /**
     * 根据患者ID和时间范围查询
     */
    @Query("SELECT v FROM VitalSignRecord v WHERE v.patientId = :patientId AND v.recordDate BETWEEN :startDate AND :endDate ORDER BY v.recordDate DESC")
    List<VitalSignRecord> findByPatientIdAndDateRange(
            @Param("patientId") Long patientId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * 获取患者最新的生命体征记录
     */
    VitalSignRecord findFirstByPatientIdOrderByRecordDateDesc(Long patientId);

    /**
     * 获取患者最近N条记录
     */
    List<VitalSignRecord> findTop10ByPatientIdOrderByRecordDateDesc(Long patientId);

    /**
     * 获取指定时间范围内的血压数据（用于趋势图）
     */
    @Query("SELECT v FROM VitalSignRecord v WHERE v.patientId = :patientId " +
           "AND v.bloodPressureSystolic IS NOT NULL " +
           "AND v.recordDate >= :startDate ORDER BY v.recordDate ASC")
    List<VitalSignRecord> findBloodPressureTrend(
            @Param("patientId") Long patientId,
            @Param("startDate") LocalDateTime startDate);

    /**
     * 获取指定时间范围内的血糖数据（用于趋势图）
     */
    @Query("SELECT v FROM VitalSignRecord v WHERE v.patientId = :patientId " +
           "AND v.bloodGlucose IS NOT NULL " +
           "AND v.recordDate >= :startDate ORDER BY v.recordDate ASC")
    List<VitalSignRecord> findBloodGlucoseTrend(
            @Param("patientId") Long patientId,
            @Param("startDate") LocalDateTime startDate);

    /**
     * 获取指定时间范围内心率数据（用于趋势图）
     */
    @Query("SELECT v FROM VitalSignRecord v WHERE v.patientId = :patientId " +
           "AND v.heartRate IS NOT NULL " +
           "AND v.recordDate >= :startDate ORDER BY v.recordDate ASC")
    List<VitalSignRecord> findHeartRateTrend(
            @Param("patientId") Long patientId,
            @Param("startDate") LocalDateTime startDate);

    /**
     * 获取指定时间范围内体重数据（用于趋势图）
     */
    @Query("SELECT v FROM VitalSignRecord v WHERE v.patientId = :patientId " +
           "AND v.weight IS NOT NULL " +
           "AND v.recordDate >= :startDate ORDER BY v.recordDate ASC")
    List<VitalSignRecord> findWeightTrend(
            @Param("patientId") Long patientId,
            @Param("startDate") LocalDateTime startDate);

    /**
     * 统计患者记录数量
     */
    long countByPatientId(Long patientId);

    /**
     * 统计指定时间范围内的记录数量
     */
    long countByPatientIdAndRecordDateBetween(Long patientId, LocalDateTime start, LocalDateTime end);

    /**
     * 获取最近有异常血压的患者列表
     */
    @Query("SELECT DISTINCT v.patientId FROM VitalSignRecord v WHERE " +
           "(v.bloodPressureSystolic >= :systolicHigh OR v.bloodPressureSystolic <= :systolicLow) " +
           "AND v.recordDate >= :since")
    List<Long> findPatientsWithAbnormalBloodPressure(
            @Param("systolicHigh") Double systolicHigh,
            @Param("systolicLow") Double systolicLow,
            @Param("since") LocalDateTime since);

    /**
     * 获取最近有异常血糖的患者列表
     */
    @Query("SELECT DISTINCT v.patientId FROM VitalSignRecord v WHERE " +
           "(v.bloodGlucose >= :glucoseHigh OR v.bloodGlucose <= :glucoseLow) " +
           "AND v.recordDate >= :since")
    List<Long> findPatientsWithAbnormalBloodGlucose(
            @Param("glucoseHigh") Double glucoseHigh,
            @Param("glucoseLow") Double glucoseLow,
            @Param("since") LocalDateTime since);

    /**
     * 删除患者的所有记录
     */
    void deleteByPatientId(Long patientId);
}
