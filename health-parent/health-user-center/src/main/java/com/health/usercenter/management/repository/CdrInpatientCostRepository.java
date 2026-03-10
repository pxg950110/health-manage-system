package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.CdrInpatientCost;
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
public interface CdrInpatientCostRepository extends JpaRepository<CdrInpatientCost, Long> {
    
    List<CdrInpatientCost> findByEmpiOrderByAdmissionDateDesc(String empi);
    
    Page<CdrInpatientCost> findByEmpi(String empi, Pageable pageable);
    
    @Query("SELECT c FROM CdrInpatientCost c WHERE " +
           "(:empi IS NULL OR c.empi = :empi) AND " +
           "(:startDate IS NULL OR c.admissionDate >= :startDate) AND " +
           "(:endDate IS NULL OR c.admissionDate <= :endDate)")
    Page<CdrInpatientCost> findByConditions(
        @Param("empi") String empi,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        Pageable pageable
    );
    
    @Query("SELECT COUNT(c) FROM CdrInpatientCost c WHERE c.empi = :empi")
    Long countByEmpi(@Param("empi") String empi);
    
    @Query("SELECT SUM(c.totalFee) FROM CdrInpatientCost c WHERE c.empi = :empi")
    BigDecimal sumTotalFeeByEmpi(@Param("empi") String empi);
    
    @Query("SELECT SUM(c.hospitalDays) FROM CdrInpatientCost c WHERE c.empi = :empi")
    Integer sumHospitalDaysByEmpi(@Param("empi") String empi);
}

