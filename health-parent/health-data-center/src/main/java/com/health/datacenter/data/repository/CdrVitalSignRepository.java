package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrVitalSign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * CDR生命体征Repository
 * 提供生命体征数据的数据库访问操作
 */
@Repository
public interface CdrVitalSignRepository extends JpaRepository<CdrVitalSign, Long> {

    /**
     * 根据患者ID查询
     */
    List<CdrVitalSign> findByPatientId(String patientId);

    /**
     * 根据患者ID按测量日期降序查询
     */
    List<CdrVitalSign> findByPatientIdOrderByMeasureDateDesc(String patientId);

    /**
     * 根据就诊ID查询
     */
    List<CdrVitalSign> findByVisitId(String visitId);

    /**
     * 根据测量类型查询
     */
    List<CdrVitalSign> findByMeasureType(String measureType);

    /**
     * 根据患者ID和测量类型查询
     */
    List<CdrVitalSign> findByPatientIdAndMeasureType(String patientId, String measureType);

    /**
     * 根据测量日期范围查询
     */
    List<CdrVitalSign> findByMeasureDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 根据患者ID和测量日期范围查询
     */
    List<CdrVitalSign> findByPatientIdAndMeasureDateBetween(String patientId, LocalDate startDate, LocalDate endDate);

    /**
     * 根据患者ID、测量类型和日期范围查询
     */
    List<CdrVitalSign> findByPatientIdAndMeasureTypeAndMeasureDateBetween(
            String patientId, String measureType, LocalDate startDate, LocalDate endDate);

    /**
     * 查询患者的最新生命体征记录
     */
    Optional<CdrVitalSign> findFirstByPatientIdOrderByMeasureDateDesc(String patientId);

    /**
     * 查询患者指定类型的最新记录
     */
    Optional<CdrVitalSign> findFirstByPatientIdAndMeasureTypeOrderByMeasureDateDesc(
            String patientId, String measureType);

    /**
     * 统计患者生命体征记录数量
     */
    long countByPatientId(String patientId);

    /**
     * 统计就诊的生命体征记录数量
     */
    long countByVisitId(String visitId);

    /**
     * 检查生命体征ID是否存在
     */
    boolean existsByVitalId(String vitalId);
}
