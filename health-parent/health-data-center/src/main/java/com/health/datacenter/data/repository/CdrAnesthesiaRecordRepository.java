package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrAnesthesiaRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * CDR麻醉记录Repository
 */
@Repository
public interface CdrAnesthesiaRecordRepository extends JpaRepository<CdrAnesthesiaRecord, Long> {

    Optional<CdrAnesthesiaRecord> findBySurgeryId(String surgeryId);

    List<CdrAnesthesiaRecord> findByEmpi(String empi);

    List<CdrAnesthesiaRecord> findByPatientId(String patientId);

    List<CdrAnesthesiaRecord> findByAnesthesiaMethod(String anesthesiaMethod);

    List<CdrAnesthesiaRecord> findByAsaGrade(String asaGrade);

    Page<CdrAnesthesiaRecord> findByEmpiOrderByAnesthesiaStartTimeDesc(String empi, Pageable pageable);

    List<CdrAnesthesiaRecord> findByAnesthesiaStartTimeBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT ar FROM CdrAnesthesiaRecord ar WHERE ar.patientId = :patientId ORDER BY ar.anesthesiaStartTime DESC")
    List<CdrAnesthesiaRecord> findLatestByPatientId(@Param("patientId") String patientId);

    @Query("SELECT COUNT(ar) FROM CdrAnesthesiaRecord ar WHERE ar.asaGrade = :grade")
    long countByAsaGrade(@Param("grade") String grade);

    @Query("SELECT ar.asaGrade, COUNT(ar) FROM CdrAnesthesiaRecord ar GROUP BY ar.asaGrade")
    List<Object[]> countGroupByAsaGrade();
}
