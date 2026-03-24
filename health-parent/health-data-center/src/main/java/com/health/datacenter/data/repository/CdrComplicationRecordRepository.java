package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrComplicationRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * CDR并发症记录Repository
 */
@Repository
public interface CdrComplicationRecordRepository extends JpaRepository<CdrComplicationRecord, Long> {

    List<CdrComplicationRecord> findBySurgeryId(String surgeryId);

    List<CdrComplicationRecord> findByEmpi(String empi);

    List<CdrComplicationRecord> findByPatientId(String patientId);

    List<CdrComplicationRecord> findByComplicationType(String complicationType);

    List<CdrComplicationRecord> findByOutcome(String outcome);

    Page<CdrComplicationRecord> findBySurgeryId(String surgeryId, Pageable pageable);

    List<CdrComplicationRecord> findByOccurrenceDateBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT cr FROM CdrComplicationRecord cr WHERE cr.surgeryId = :surgeryId ORDER BY cr.occurrenceDate")
    List<CdrComplicationRecord> findBySurgeryIdOrdered(@Param("surgeryId") String surgeryId);

    @Query("SELECT COUNT(cr) FROM CdrComplicationRecord cr WHERE cr.complicationType = :type")
    long countByComplicationType(@Param("type") String type);

    @Query("SELECT cr.complicationType, COUNT(cr) FROM CdrComplicationRecord cr GROUP BY cr.complicationType")
    List<Object[]> countGroupByComplicationType();

    @Query("SELECT cr.outcome, COUNT(cr) FROM CdrComplicationRecord cr GROUP BY cr.outcome")
    List<Object[]> countGroupByOutcome();
}
