package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrLabOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * CDR检验申请Repository
 * 提供检验申请数据的数据库访问操作
 */
@Repository
public interface CdrLabOrderRepository extends JpaRepository<CdrLabOrder, Long> {

    /**
     * 根据患者ID查询
     */
    List<CdrLabOrder> findByPatientId(String patientId);

    /**
     * 根据患者ID按申请日期降序查询
     */
    List<CdrLabOrder> findByPatientIdOrderByOrderDateDesc(String patientId);

    /**
     * 根据就诊ID查询
     */
    List<CdrLabOrder> findByVisitId(String visitId);

    /**
     * 根据申请单号查询
     */
    Optional<CdrLabOrder> findByOrderNo(String orderNo);

    /**
     * 根据申请日期范围查询
     */
    List<CdrLabOrder> findByOrderDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 根据患者ID和申请日期范围查询
     */
    List<CdrLabOrder> findByPatientIdAndOrderDateBetween(String patientId, LocalDate startDate, LocalDate endDate);

    /**
     * 根据科室编码查询
     */
    List<CdrLabOrder> findByDeptCode(String deptCode);

    /**
     * 根据医生编码查询
     */
    List<CdrLabOrder> findByDoctorCode(String doctorCode);

    /**
     * 根据标本类型查询
     */
    List<CdrLabOrder> findBySpecimenType(String specimenType);

    /**
     * 根据状态查询
     */
    List<CdrLabOrder> findByStatus(String status);

    /**
     * 根据患者ID和状态查询
     */
    List<CdrLabOrder> findByPatientIdAndStatus(String patientId, String status);

    /**
     * 统计患者检验申请数量
     */
    long countByPatientId(String patientId);

    /**
     * 统计就诊的检验申请数量
     */
    long countByVisitId(String visitId);

    /**
     * 检查申请单号是否存在
     */
    boolean existsByOrderNo(String orderNo);
}
