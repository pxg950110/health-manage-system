package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrPatientMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * CDR患者主索引Repository
 * 提供患者主索引数据的数据库访问操作
 */
@Repository
public interface CdrPatientMasterRepository extends JpaRepository<CdrPatientMaster, Long> {

    /**
     * 根据患者ID查询
     */
    Optional<CdrPatientMaster> findByPatientId(String patientId);

    /**
     * 根据EMPI查询
     */
    Optional<CdrPatientMaster> findByEmpi(String empi);

    /**
     * 根据身份证号查询
     */
    Optional<CdrPatientMaster> findByIdCard(String idCard);

    /**
     * 根据手机号查询
     */
    List<CdrPatientMaster> findByPhone(String phone);

    /**
     * 根据来源系统查询
     */
    List<CdrPatientMaster> findBySourceSystem(String sourceSystem);

    /**
     * 根据来源系统和患者ID查询
     */
    Optional<CdrPatientMaster> findBySourceSystemAndPatientId(String sourceSystem, String patientId);

    /**
     * 根据创建日期范围查询
     */
    List<CdrPatientMaster> findByCreatedAtBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 根据姓名模糊查询
     */
    List<CdrPatientMaster> findByPatientNameContaining(String patientName);

    /**
     * 统计来源系统的患者数量
     */
    long countBySourceSystem(String sourceSystem);

    /**
     * 检查患者ID是否存在
     */
    boolean existsByPatientId(String patientId);

    /**
     * 检查EMPI是否存在
     */
    boolean existsByEmpi(String empi);
}
