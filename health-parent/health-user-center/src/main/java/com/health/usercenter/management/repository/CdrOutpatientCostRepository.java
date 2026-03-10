package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.CdrOutpatientCost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface CdrOutpatientCostRepository extends JpaRepository<CdrOutpatientCost, Long> {
    
    List<CdrOutpatientCost> findByEmpiOrderByVisitDateDesc(String empi);
    
    Page<CdrOutpatientCost> findByEmpi(String empi, Pageable pageable);
    
    @Query("SELECT c FROM CdrOutpatientCost c WHERE " +
           "(:empi IS NULL OR c.empi = :empi) AND " +
           "(:startDate IS NULL OR c.visitDate >= :startDate) AND " +
           "(:endDate IS NULL OR c.visitDate <= :endDate)")
    Page<CdrOutpatientCost> findByConditions(
        @Param("empi") String empi,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        Pageable pageable
    );
    
    @Query("SELECT COUNT(c) FROM CdrOutpatientCost c WHERE c.empi = :empi")
    Long countByEmpi(@Param("empi") String empi);
    
    @Query("SELECT SUM(c.totalFee) FROM CdrOutpatientCost c WHERE c.empi = :empi")
    BigDecimal sumTotalFeeByEmpi(@Param("empi") String empi);
    
    @Query("SELECT SUM(c.insurancePay) FROM CdrOutpatientCost c WHERE c.empi = :empi")
    BigDecimal sumInsurancePayByEmpi(@Param("empi") String empi);
}

