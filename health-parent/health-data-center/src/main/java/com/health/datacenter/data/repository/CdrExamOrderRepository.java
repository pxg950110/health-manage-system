package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrExamOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * CDR检查申请Repository
 * 提供检查申请数据的数据库访问操作
 */
@Repository
public interface CdrExamOrderRepository extends JpaRepository<CdrExamOrder, Long> {

    /**
     * 根据患者ID查询
     */
    List<CdrExamOrder> findByPatientId(String patientId);

    /**
     * 根据患者ID按申请日期降序查询
     */
    List<CdrExamOrder> findByPatientIdOrderByOrderDateDesc(String patientId);

    /**
     * 根据就诊ID查询
     */
    List<CdrExamOrder> findByVisitId(String visitId);

    /**
     * 根据申请单号查询
     */
    Optional<CdrExamOrder> findByOrderNo(String orderNo);

    /**
     * 根据申请日期范围查询
     */
    List<CdrExamOrder> findByOrderDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 根据患者ID和申请日期范围查询
     */
    List<CdrExamOrder> findByPatientIdAndOrderDateBetween(String patientId, LocalDate startDate, LocalDate endDate);

    /**
     * 根据科室编码查询
     */
    List<CdrExamOrder> findByDeptCode(String deptCode);

    /**
     * 根据医生编码查询
     */
    List<CdrExamOrder> findByDoctorCode(String doctorCode);

    /**
     * 根据检查部位查询
     */
    List<CdrExamOrder> findByExamPart(String examPart);

    /**
     * 根据状态查询
     */
    List<CdrExamOrder> findByStatus(String status);

    /**
     * 根据患者ID和状态查询
     */
    List<CdrExamOrder> findByPatientIdAndStatus(String patientId, String status);

    /**
     * 统计患者检查申请数量
     */
    long countByPatientId(String patientId);

    /**
     * 统计就诊的检查申请数量
     */
    long countByVisitId(String visitId);

    /**
     * 检查申请单号是否存在
     */
    boolean existsByOrderNo(String orderNo);

    /**
     * 根据申请ID查询
     */
    Optional<CdrExamOrder> findByOrderId(String orderId);
}
