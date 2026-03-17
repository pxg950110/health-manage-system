package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.SpecialDiseaseIndicator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 专病指标监测 Repository
 */
@Repository
public interface SpecialDiseaseIndicatorRepository extends JpaRepository<SpecialDiseaseIndicator, Long>, JpaSpecificationExecutor<SpecialDiseaseIndicator> {

    /**
     * 根据专病档案ID查询
     */
    List<SpecialDiseaseIndicator> findByRecordIdOrderByMeasureDateDesc(Long recordId);

    /**
     * 根据专病档案ID分页查询
     */
    Page<SpecialDiseaseIndicator> findByRecordIdOrderByMeasureDateDesc(Long recordId, Pageable pageable);

    /**
     * 根据患者ID查询
     */
    List<SpecialDiseaseIndicator> findByPatientIdOrderByMeasureDateDesc(Long patientId);

    /**
     * 根据指标编码查询
     */
    List<SpecialDiseaseIndicator> findByIndicatorCodeOrderByMeasureDateDesc(String indicatorCode);

    /**
     * 根据专病档案ID和指标编码查询
     */
    List<SpecialDiseaseIndicator> findByRecordIdAndIndicatorCodeOrderByMeasureDateDesc(Long recordId, String indicatorCode);

    /**
     * 获取指定指标的最新值
     */
    Optional<SpecialDiseaseIndicator> findFirstByRecordIdAndIndicatorCodeOrderByMeasureDateDesc(Long recordId, String indicatorCode);

    /**
     * 获取专病档案的最新指标列表
     */
    @Query("SELECT i FROM SpecialDiseaseIndicator i WHERE i.recordId = :recordId AND i.measureDate = " +
           "(SELECT MAX(i2.measureDate) FROM SpecialDiseaseIndicator i2 WHERE i2.recordId = :recordId AND i2.indicatorCode = i.indicatorCode)")
    List<SpecialDiseaseIndicator> findLatestIndicatorsByRecordId(@Param("recordId") Long recordId);

    /**
     * 查询异常指标
     */
    List<SpecialDiseaseIndicator> findByRecordIdAndIsAbnormalTrueOrderByMeasureDateDesc(Long recordId);

    /**
     * 查询指定时间范围内的指标
     */
    @Query("SELECT i FROM SpecialDiseaseIndicator i WHERE i.recordId = :recordId AND i.indicatorCode = :indicatorCode " +
           "AND i.measureDate BETWEEN :start AND :end ORDER BY i.measureDate ASC")
    List<SpecialDiseaseIndicator> findByRecordIdAndIndicatorCodeAndMeasureDateBetween(
        @Param("recordId") Long recordId,
        @Param("indicatorCode") String indicatorCode,
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end
    );

    /**
     * 统计指定档案的异常指标数量
     */
    @Query("SELECT COUNT(DISTINCT i.indicatorCode) FROM SpecialDiseaseIndicator i WHERE i.recordId = :recordId AND i.isAbnormal = true")
    long countAbnormalIndicatorsByRecordId(@Param("recordId") Long recordId);

    /**
     * 统计指定患者的指标记录数
     */
    long countByPatientId(Long patientId);

    /**
     * 查询患者最近的异常指标
     */
    @Query("SELECT i FROM SpecialDiseaseIndicator i WHERE i.patientId = :patientId AND i.isAbnormal = true " +
           "ORDER BY i.measureDate DESC")
    List<SpecialDiseaseIndicator> findRecentAbnormalIndicators(@Param("patientId") Long patientId, Pageable pageable);

    /**
     * 获取指定指标的历史趋势数据
     */
    @Query(value = "SELECT i FROM SpecialDiseaseIndicator i WHERE i.recordId = :recordId " +
           "AND i.indicatorCode IN :indicatorCodes ORDER BY i.measureDate ASC")
    List<SpecialDiseaseIndicator> findTrendData(
        @Param("recordId") Long recordId,
        @Param("indicatorCodes") List<String> indicatorCodes
    );

    /**
     * 获取专病档案的所有指标编码
     */
    @Query("SELECT DISTINCT i.indicatorCode FROM SpecialDiseaseIndicator i WHERE i.recordId = :recordId")
    List<String> findDistinctIndicatorCodesByRecordId(@Param("recordId") Long recordId);
}
