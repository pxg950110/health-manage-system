package com.health.datacenter.cdr.repository;

import com.health.datacenter.cdr.entity.CdrLabReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * CDR检验报告 Repository
 */
// Disabled: legacy repository, use data.repository.CdrLabReportRepository instead
// @Repository
public interface CdrLabReportRepository extends JpaRepository<CdrLabReport, Long> {

    /**
     * 根据EMPI查询检验报告
     */
    List<CdrLabReport> findByEmpi(String empi);

    /**
     * 根据EMPI查询检验报告（按日期降序）
     */
    List<CdrLabReport> findByEmpiOrderByReportDateDesc(String empi);

    /**
     * 根据EMPI和检验类型查询
     */
    List<CdrLabReport> findByEmpiAndExamType(String empi, String examType);

    /**
     * 根据EMPI和日期范围查询
     */
    @Query("SELECT r FROM CdrLabReport r WHERE r.empi = :empi AND r.reportDate BETWEEN :startDate AND :endDate ORDER BY r.reportDate DESC")
    List<CdrLabReport> findByEmpiAndDateRange(
            @Param("empi") String empi,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);

    /**
     * 根据EMPI和项目代码查询
     */
    @Query("SELECT DISTINCT r FROM CdrLabReport r JOIN r.results res WHERE r.empi = :empi AND EXISTS (SELECT 1 FROM CdrLabReport.results sub_results WHERE sub_results.report_id = r.id AND sub_results.item_code IN :itemCodes)")
    List<CdrLabReport> findByEmpiAndItemCodes(
            @Param("empi") String empi,
            @Param("itemCodes") List<String> itemCodes);

    /**
     * 获取最新的检验报告
     */
    @Query("SELECT r FROM CdrLabReport r WHERE r.empi = :empi ORDER BY r.reportDate DESC LIMIT :limit")
    List<CdrLabReport> findLatestReports(
            @Param("empi") String empi,
            @Param("limit") int limit);

    /**
     * 统计异常结果数量
     */
    @Query("SELECT COUNT(DISTINCT r) FROM CdrLabReport r JOIN r.results res WHERE r.empi = :empi AND EXISTS (SELECT 1 FROM CdrLabReport.results sub_results WHERE sub_results.report_id = r.id AND sub_results.abnormalFlag != 'N')")
    long countAbnormalReports(@Param("empi") String empi);

    /**
     * 获取检验趋势数据
     */
    @Query("SELECT r.reportDate, res.itemCode, res.resultValue, res.abnormalFlag " +
           "FROM CdrLabReport r " +
           "JOIN r.results res " +
           "WHERE r.empi = :empi AND res.itemCode = :itemCode " +
           "ORDER BY r.reportDate DESC")
    List<Object[]> getLabTrend(
            @Param("empi") String empi,
            @Param("itemCode") String itemCode);
}
