package com.health.datacenter.cdr.repository;

import com.health.datacenter.cdr.entity.CdrDiagnosis;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * CDR诊断记录 Repository
 */
@Repository
public interface CdrDiagnosisRepository extends JpaRepository<CdrDiagnosis, Long> {

    /**
     * 根据EMPI查询诊断记录
     */
    List<CdrDiagnosis> findByEmpiOrderByDiagnosisDateDesc(String empi);

    /**
     * 根据诊断代码前缀查询
     */
    List<CdrDiagnosis> findByDiagnosisCodeStartingWith(String prefix);

    /**
     * 根据诊断代码查询
     */
    List<CdrDiagnosis> findByDiagnosisCode(String diagnosisCode);

    /**
     * 根据EMPI和诊断代码查询
     */
    List<CdrDiagnosis> findByEmpiAndDiagnosisCode(String empi, String diagnosisCode);

    /**
     * 搜索诊断记录
     */
    @Query("SELECT d FROM CdrDiagnosis d WHERE " +
           "(:empi IS NULL OR d.empi = :empi) AND " +
           "(:diagnosisCode IS NULL OR d.diagnosisCode LIKE %:diagnosisCode%) AND " +
           "(:diagnosisName IS NULL OR d.diagnosisName LIKE %:diagnosisName%) AND " +
           "(:deptCode IS NULL OR d.deptCode = :deptCode) AND " +
           "(:startDate IS NULL OR d.diagnosisDate >= :startDate) AND " +
           "(:endDate IS NULL OR d.diagnosisDate <= :endDate)")
    Page<CdrDiagnosis> searchDiagnoses(
            @Param("empi") String empi,
            @Param("diagnosisCode") String diagnosisCode,
            @Param("diagnosisName") String diagnosisName,
            @Param("deptCode") String deptCode,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            Pageable pageable);

    /**
     * 查询指定时间范围内的诊断记录
     */
    @Query("SELECT d FROM CdrDiagnosis d WHERE d.diagnosisDate >= :startDate AND d.diagnosisDate <= :endDate")
    List<CdrDiagnosis> findByDateRange(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);

    /**
     * 统计患者诊断次数
     */
    @Query("SELECT COUNT(d) FROM CdrDiagnosis d WHERE d.empi = :empi AND d.diagnosisCode LIKE :codePrefix%")
    Long countByEmpiAndCodePrefix(@Param("empi") String empi, @Param("codePrefix") String codePrefix);

    /**
     * 获取患者主要诊断
     */
    @Query("SELECT d FROM CdrDiagnosis d WHERE d.empi = :empi AND d.diagnosisType = 'main' ORDER BY d.diagnosisDate DESC")
    List<CdrDiagnosis> findMainDiagnosesByEmpi(@Param("empi") String empi);

    /**
     * 获取患者的所有诊断代码
     */
    @Query("SELECT DISTINCT d.diagnosisCode FROM CdrDiagnosis d WHERE d.empi = :empi")
    List<String> findDistinctDiagnosisCodesByEmpi(@Param("empi") String empi);

    /**
     * 批量查询诊断记录
     */
    @Query("SELECT d FROM CdrDiagnosis d WHERE d.empi IN :empis ORDER BY d.diagnosisDate DESC")
    List<CdrDiagnosis> findByEmpiIn(@Param("empis") List<String> empis);
}
