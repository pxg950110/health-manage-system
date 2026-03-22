package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrDiagnosis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * CDR诊断记录Repository
 * 提供诊断数据的数据库访问操作
 */
@Repository
public interface CdrDiagnosisRepository extends JpaRepository<CdrDiagnosis, Long> {

    /**
     * 根据患者ID查询
     */
    List<CdrDiagnosis> findByPatientId(String patientId);

    /**
     * 根据患者ID按诊断日期降序查询
     */
    List<CdrDiagnosis> findByPatientIdOrderByDiagnosisDateDesc(String patientId);

    /**
     * 根据就诊ID查询
     */
    List<CdrDiagnosis> findByVisitId(String visitId);

    /**
     * 根据诊断编码查询
     */
    List<CdrDiagnosis> findByDiagnosisCode(String diagnosisCode);

    /**
     * 根据诊断ID查询
     */
    Optional<CdrDiagnosis> findByDiagnosisId(String diagnosisId);

    /**
     * 根据诊断编码前缀查询（支持ICD-10编码前缀匹配）
     */
    List<CdrDiagnosis> findByDiagnosisCodeStartingWith(String prefix);

    /**
     * 根据EMPI按诊断日期降序查询
     */
    List<CdrDiagnosis> findByEmpiOrderByDiagnosisDateDesc(String empi);

    /**
     * 根据诊断类型查询
     */
    List<CdrDiagnosis> findByDiagnosisType(String diagnosisType);

    /**
     * 根据诊断日期范围查询
     */
    List<CdrDiagnosis> findByDiagnosisDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 根据患者ID和诊断日期范围查询
     */
    List<CdrDiagnosis> findByPatientIdAndDiagnosisDateBetween(String patientId, LocalDate startDate, LocalDate endDate);

    /**
     * 根据患者ID和诊断类型查询
     */
    List<CdrDiagnosis> findByPatientIdAndDiagnosisType(String patientId, String diagnosisType);

    /**
     * 根据就诊类型查询
     */
    List<CdrDiagnosis> findByVisitType(String visitType);

    /**
     * 根据医生编码查询
     */
    List<CdrDiagnosis> findByDoctorCode(String doctorCode);

    /**
     * 根据患者ID和就诊类型查询，按诊断日期降序
     */
    List<CdrDiagnosis> findByPatientIdAndVisitTypeOrderByDiagnosisDateDesc(String patientId, String visitType);

    /**
     * 统计患者诊断记录数
     */
    long countByPatientId(String patientId);

    /**
     * 统计指定诊断类型的记录数
     */
    long countByDiagnosisType(String diagnosisType);

    /**
     * 检查诊断ID是否存在
     */
    boolean existsByDiagnosisId(String diagnosisId);
}
