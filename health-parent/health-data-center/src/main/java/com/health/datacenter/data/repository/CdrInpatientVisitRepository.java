package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrInpatientVisit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * CDR住院记录Repository
 * 提供住院就诊数据的数据库访问操作
 */
@Repository
public interface CdrInpatientVisitRepository extends JpaRepository<CdrInpatientVisit, Long> {

    /**
     * 根据患者ID查询
     */
    List<CdrInpatientVisit> findByPatientId(String patientId);

    /**
     * 根据患者ID按入院日期降序查询
     */
    List<CdrInpatientVisit> findByPatientIdOrderByAdmissionDateDesc(String patientId);

    /**
     * 根据EMPI查询
     */
    List<CdrInpatientVisit> findByEmpi(String empi);

    /**
     * 根据EMPI按入院日期降序查询
     */
    List<CdrInpatientVisit> findByEmpiOrderByAdmissionDateDesc(String empi);

    /**
     * 根据住院号查询
     */
    Optional<CdrInpatientVisit> findByAdmissionNo(String admissionNo);

    /**
     * 根据入院日期范围查询
     */
    List<CdrInpatientVisit> findByAdmissionDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 根据患者ID和入院日期范围查询
     */
    List<CdrInpatientVisit> findByPatientIdAndAdmissionDateBetween(String patientId, LocalDate startDate, LocalDate endDate);

    /**
     * 根据出院日期范围查询
     */
    List<CdrInpatientVisit> findByDischargeDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 根据科室编码查询
     */
    List<CdrInpatientVisit> findByDeptCode(String deptCode);

    /**
     * 根据住院状态查询
     */
    List<CdrInpatientVisit> findByAdmissionStatus(String admissionStatus);

    /**
     * 查询在院患者
     */
    List<CdrInpatientVisit> findByAdmissionStatusAndDischargeDateIsNull(String admissionStatus);

    /**
     * 根据病房号查询
     */
    List<CdrInpatientVisit> findByWardNo(String wardNo);

    /**
     * 根据床位号查询
     */
    List<CdrInpatientVisit> findByBedNo(String bedNo);

    /**
     * 统计患者住院次数
     */
    long countByPatientId(String patientId);

    /**
     * 统计EMPI住院次数
     */
    long countByEmpi(String empi);

    /**
     * 统计当前在院患者数
     */
    long countByAdmissionStatusAndDischargeDateIsNull(String admissionStatus);

    /**
     * 检查住院号是否存在
     */
    boolean existsByAdmissionNo(String admissionNo);
}
