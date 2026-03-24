package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrImplantRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * CDR植入物记录Repository
 */
@Repository
public interface CdrImplantRecordRepository extends JpaRepository<CdrImplantRecord, Long> {

    List<CdrImplantRecord> findBySurgeryId(String surgeryId);

    List<CdrImplantRecord> findByImplantType(String implantType);

    List<CdrImplantRecord> findByManufacturer(String manufacturer);

    List<CdrImplantRecord> findByBatchNo(String batchNo);

    Page<CdrImplantRecord> findBySurgeryId(String surgeryId, Pageable pageable);

    List<CdrImplantRecord> findByExpiryDateBefore(LocalDate date);

    List<CdrImplantRecord> findByExpiryDateBetween(LocalDate start, LocalDate end);

    @Query("SELECT ir FROM CdrImplantRecord ir WHERE ir.surgeryId = :surgeryId ORDER BY ir.id")
    List<CdrImplantRecord> findBySurgeryIdOrdered(@Param("surgeryId") String surgeryId);

    @Query("SELECT COUNT(ir) FROM CdrImplantRecord ir WHERE ir.implantType = :type")
    long countByImplantType(@Param("type") String type);

    @Query("SELECT ir.implantType, COUNT(ir) FROM CdrImplantRecord ir GROUP BY ir.implantType")
    List<Object[]> countGroupByImplantType();

    @Query("SELECT ir.manufacturer, COUNT(ir) FROM CdrImplantRecord ir GROUP BY ir.manufacturer ORDER BY COUNT(ir) DESC")
    List<Object[]> countGroupByManufacturer();
}
