package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.CdrCostSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CdrCostSummaryRepository extends JpaRepository<CdrCostSummary, Long> {
    
    List<CdrCostSummary> findByEmpiOrderBySummaryMonthDesc(String empi);
    
    Optional<CdrCostSummary> findByEmpiAndSummaryMonth(String empi, String summaryMonth);
    
    @Query("SELECT s FROM CdrCostSummary s WHERE s.empi = :empi AND s.summaryMonth >= :startMonth AND s.summaryMonth <= :endMonth ORDER BY s.summaryMonth")
    List<CdrCostSummary> findByEmpiAndMonthRange(
        @Param("empi") String empi,
        @Param("startMonth") String startMonth,
        @Param("endMonth") String endMonth
    );
}

