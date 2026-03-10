package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.OutpatientDiagnosis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 门诊诊断数据访问接口
 * <p>
 * 提供门诊诊断记录的CRUD操作和复杂查询功能
 * </p>
 *
 * @author Health Management System
 * @since 1.0.0
 */
@Repository
public interface OutpatientDiagnosisRepository extends JpaRepository<OutpatientDiagnosis, Long> {

    /**
     * 根据就诊ID查询诊断列表
     *
     * @param visitId 就诊ID
     * @return 诊断列表
     */
    List<OutpatientDiagnosis> findByVisitId(Long visitId);

    /**
     * 根据就诊ID查询主要诊断
     *
     * @param visitId 就诊ID
     * @return 主要诊断
     */
    @Query("SELECT d FROM OutpatientDiagnosis d WHERE d.visitId = :visitId AND d.diagnosisType = 'MAIN'")
    OutpatientDiagnosis findMainDiagnosisByVisitId(@Param("visitId") Long visitId);

    /**
     * 根据ICD编码查询诊断列表
     *
     * @param icdCode ICD编码
     * @return 诊断列表
     */
    @Query("SELECT d FROM OutpatientDiagnosis d WHERE d.diagnosisCode = :icdCode")
    List<OutpatientDiagnosis> findByIcdCode(@Param("icdCode") String icdCode);

    /**
     * 根据患者ID查询诊断列表
     *
     * @param patientId 患者ID
     * @return 诊断列表
     */
    List<OutpatientDiagnosis> findByPatientId(Long patientId);

    /**
     * 根据诊断日期范围查询诊断列表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 诊断列表
     */
    List<OutpatientDiagnosis> findByDiagnosisDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 根据患者ID和诊断日期范围查询诊断列表
     *
     * @param patientId 患者ID
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 诊断列表
     */
    @Query("SELECT d FROM OutpatientDiagnosis d WHERE d.patientId = :patientId " +
           "AND d.diagnosisDate BETWEEN :startDate AND :endDate ORDER BY d.diagnosisDate DESC")
    List<OutpatientDiagnosis> findByPatientIdAndDiagnosisDateBetween(
            @Param("patientId") Long patientId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    /**
     * 根据诊断编码和诊断日期范围查询诊断列表
     *
     * @param diagnosisCode 诊断编码
     * @param startDate     开始日期
     * @param endDate       结束日期
     * @return 诊断列表
     */
    @Query("SELECT d FROM OutpatientDiagnosis d WHERE d.diagnosisCode = :diagnosisCode " +
           "AND d.diagnosisDate BETWEEN :startDate AND :endDate")
    List<OutpatientDiagnosis> findByDiagnosisCodeAndDiagnosisDateBetween(
            @Param("diagnosisCode") String diagnosisCode,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    /**
     * 统计指定日期范围内的诊断数量
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 诊断数量
     */
    long countByDiagnosisDateBetween(LocalDate startDate, LocalDate endDate);
}

