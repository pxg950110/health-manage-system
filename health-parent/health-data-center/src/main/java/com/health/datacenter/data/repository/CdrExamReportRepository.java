package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrExamReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * CDR检查报告Repository
 * 提供检查报告数据的数据库访问操作
 */
@Repository
public interface CdrExamReportRepository extends JpaRepository<CdrExamReport, Long> {

    /**
     * 根据患者ID查询
     */
    List<CdrExamReport> findByPatientId(String patientId);

    /**
     * 根据患者ID按报告日期降序查询
     */
    List<CdrExamReport> findByPatientIdOrderByReportDateDesc(String patientId);

    /**
     * 根据申请ID查询
     */
    List<CdrExamReport> findByOrderId(String orderId);

    /**
     * 根据报告号查询
     */
    Optional<CdrExamReport> findByReportNo(String reportNo);

    /**
     * 根据报告日期范围查询
     */
    List<CdrExamReport> findByReportDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 根据患者ID和报告日期范围查询
     */
    List<CdrExamReport> findByPatientIdAndReportDateBetween(String patientId, LocalDate startDate, LocalDate endDate);

    /**
     * 根据检查类型查询
     */
    List<CdrExamReport> findByExamType(String examType);

    /**
     * 根据检查部位查询
     */
    List<CdrExamReport> findByExamPart(String examPart);

    /**
     * 根据报告状态查询
     */
    List<CdrExamReport> findByReportStatus(String reportStatus);

    /**
     * 根据患者ID和报告状态查询
     */
    List<CdrExamReport> findByPatientIdAndReportStatus(String patientId, String reportStatus);

    /**
     * 根据审核医生查询
     */
    List<CdrExamReport> findByReviewDoctor(String reviewDoctor);

    /**
     * 根据审核日期范围查询
     */
    List<CdrExamReport> findByReviewTimeBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 根据诊断结论模糊查询
     */
    List<CdrExamReport> findByImpressionContaining(String impression);

    /**
     * 统计患者检查报告数量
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
