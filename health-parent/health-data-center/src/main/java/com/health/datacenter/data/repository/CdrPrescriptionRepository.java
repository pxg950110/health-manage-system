package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrPrescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * CDR处方记录Repository
 * 提供处方数据的数据库访问操作
 */
@Repository
public interface CdrPrescriptionRepository extends JpaRepository<CdrPrescription, Long> {

    /**
     * 根据患者ID查询
     */
    List<CdrPrescription> findByPatientId(String patientId);

    /**
     * 根据患者ID按处方日期降序查询
     */
    List<CdrPrescription> findByPatientIdOrderByPrescriptionDateDesc(String patientId);

    /**
     * 根据就诊ID查询
     */
    List<CdrPrescription> findByVisitId(String visitId);

    /**
     * 根据处方号查询
     */
    Optional<CdrPrescription> findByPrescriptionNo(String prescriptionNo);

    /**
     * 根据处方日期范围查询
     */
    List<CdrPrescription> findByPrescriptionDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 根据患者ID和日期范围查询
     */
    List<CdrPrescription> findByPatientIdAndPrescriptionDateBetween(String patientId, LocalDate startDate, LocalDate endDate);

    /**
     * 根据科室编码查询
     */
    List<CdrPrescription> findByDeptCode(String deptCode);

    /**
     * 根据医生编码查询
     */
    List<CdrPrescription> findByDoctorCode(String doctorCode);

    /**
     * 根据状态查询
     */
    List<CdrPrescription> findByStatus(String status);

    /**
     * 根据患者ID和状态查询
     */
    List<CdrPrescription> findByPatientIdAndStatus(String patientId, String status);

    /**
     * 统计患者处方数量
     */
    long countByPatientId(String patientId);

    /**
     * 统计就诊的处方数量
     */
    long countByVisitId(String visitId);

    /**
     * 检查处方号是否存在
     */
    boolean existsByPrescriptionNo(String prescriptionNo);

    /**
     * 根据处方ID查询
     */
    Optional<CdrPrescription> findByPrescriptionId(String prescriptionId);

    /**
     * 检查处方ID是否存在
     */
    boolean existsByPrescriptionId(String prescriptionId);
}
