package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrLabResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * CDR检验结果Repository
 * 提供检验结果数据的数据库访问操作
 */
@Repository
public interface CdrLabResultRepository extends JpaRepository<CdrLabResult, Long> {

    /**
     * 根据报告ID查询
     */
    List<CdrLabResult> findByReportId(String reportId);

    /**
     * 根据患者ID查询
     */
    List<CdrLabResult> findByPatientId(String patientId);

    /**
     * 根据患者ID和项目编码查询
     */
    List<CdrLabResult> findByPatientIdAndItemCode(String patientId, String itemCode);

    /**
     * 根据项目编码查询
     */
    List<CdrLabResult> findByItemCode(String itemCode);

    /**
     * 根据检验日期范围查询
     */
    List<CdrLabResult> findByTestDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 根据患者ID和检验日期范围查询
     */
    List<CdrLabResult> findByPatientIdAndTestDateBetween(String patientId, LocalDate startDate, LocalDate endDate);

    /**
     * 根据异常标识查询
     */
    List<CdrLabResult> findByAbnormalFlag(String abnormalFlag);

    /**
     * 根据患者ID查询异常结果
     */
    List<CdrLabResult> findByPatientIdAndAbnormalFlag(String patientId, String abnormalFlag);

    /**
     * 根据项目名称模糊查询
     */
    List<CdrLabResult> findByItemNameContaining(String itemName);

    /**
     * 统计报告的结果数量
     */
    long countByReportId(String reportId);

    /**
     * 统计患者的检验结果数量
     */
    long countByPatientId(String patientId);

    /**
     * 统计患者异常结果数量
     */
    long countByPatientIdAndAbnormalFlag(String patientId, String abnormalFlag);
}
