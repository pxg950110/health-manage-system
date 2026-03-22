package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrLabReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * CDR检验报告Repository
 * 提供检验报告数据的数据库访问操作
 */
@Repository
public interface CdrLabReportRepository extends JpaRepository<CdrLabReport, Long> {

    /**
     * 根据患者ID查询
     */
    List<CdrLabReport> findByPatientId(String patientId);

    /**
     * 根据患者ID按报告日期降序查询
     */
    List<CdrLabReport> findByPatientIdOrderByReportDateDesc(String patientId);

    /**
     * 根据EMPI按报告日期降序查询
     */
    List<CdrLabReport> findByEmpiOrderByReportDateDesc(String empi);

    /**
     * 根据申请ID查询
     */
    List<CdrLabReport> findByOrderId(String orderId);

    /**
     * 根据报告号查询
     */
    Optional<CdrLabReport> findByReportNo(String reportNo);

    /**
     * 根据报告日期范围查询
     */
    List<CdrLabReport> findByReportDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 根据患者ID和报告日期范围查询
     */
    List<CdrLabReport> findByPatientIdAndReportDateBetween(String patientId, LocalDate startDate, LocalDate endDate);

    /**
     * 根据检验类型查询
     */
    List<CdrLabReport> findByExamType(String examType);

    /**
     * 根据标本类型查询
     */
    List<CdrLabReport> findBySpecimenType(String specimenType);

    /**
     * 根据报告状态查询
     */
    List<CdrLabReport> findByReportStatus(String reportStatus);

    /**
     * 根据患者ID和报告状态查询
     */
    List<CdrLabReport> findByPatientIdAndReportStatus(String patientId, String reportStatus);

    /**
     * 根据审核医生查询
     */
    List<CdrLabReport> findByReviewDoctor(String reviewDoctor);

    /**
     * 根据审核日期范围查询
     */
    List<CdrLabReport> findByReviewTimeBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 统计患者检验报告数量
     */
    long countByPatientId(String patientId);

    /**
     * 统计申请的报告数量
     */
    long countByOrderId(String orderId);

    /**
     * 检查报告号是否存在
     */
    boolean existsByReportNo(String reportNo);
}
