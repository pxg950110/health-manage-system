package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrOutpatientVisit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * CDR门诊记录Repository
 * 提供门诊就诊数据的数据库访问操作
 */
@Repository
public interface CdrOutpatientVisitRepository extends JpaRepository<CdrOutpatientVisit, Long> {

    /**
     * 根据患者ID查询
     */
    List<CdrOutpatientVisit> findByPatientId(String patientId);

    /**
     * 根据患者ID按就诊日期降序查询
     */
    List<CdrOutpatientVisit> findByPatientIdOrderByVisitDateDesc(String patientId);

    /**
     * 根据EMPI查询
     */
    List<CdrOutpatientVisit> findByEmpi(String empi);

    /**
     * 根据EMPI按就诊日期降序查询
     */
    List<CdrOutpatientVisit> findByEmpiOrderByVisitDateDesc(String empi);

    /**
     * 根据就诊号查询
     */
    Optional<CdrOutpatientVisit> findByVisitNo(String visitNo);

    /**
     * 根据就诊日期范围查询
     */
    List<CdrOutpatientVisit> findByVisitDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 根据患者ID和日期范围查询
     */
    List<CdrOutpatientVisit> findByPatientIdAndVisitDateBetween(String patientId, LocalDate startDate, LocalDate endDate);

    /**
     * 根据EMPI和日期范围查询
     */
    List<CdrOutpatientVisit> findByEmpiAndVisitDateBetween(String empi, LocalDate startDate, LocalDate endDate);

    /**
     * 根据科室编码查询
     */
    List<CdrOutpatientVisit> findByDeptCode(String deptCode);

    /**
     * 根据状态查询
     */
    List<CdrOutpatientVisit> findByStatus(String status);

    /**
     * 根据就诊类型查询
     */
    List<CdrOutpatientVisit> findByVisitType(String visitType);

    /**
     * 根据医生编码查询
     */
    List<CdrOutpatientVisit> findByDoctorCode(String doctorCode);

    /**
     * 统计患者门诊次数
     */
    long countByPatientId(String patientId);

    /**
     * 统计EMPI门诊次数
     */
    long countByEmpi(String empi);

    /**
     * 检查就诊号是否存在
     */
    boolean existsByVisitNo(String visitNo);
}
