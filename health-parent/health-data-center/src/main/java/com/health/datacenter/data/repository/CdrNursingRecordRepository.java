package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrNursingRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * CDR护理记录Repository
 */
@Repository
public interface CdrNursingRecordRepository extends JpaRepository<CdrNursingRecord, Long> {

    List<CdrNursingRecord> findByEmpi(String empi);

    List<CdrNursingRecord> findByPatientId(String patientId);

    List<CdrNursingRecord> findByVisitId(String visitId);

    List<CdrNursingRecord> findByNursingLevel(String nursingLevel);

    Page<CdrNursingRecord> findByEmpiOrderByRecordDateDesc(String empi, Pageable pageable);

    List<CdrNursingRecord> findByEmpiAndRecordDateBetween(String empi, LocalDate startDate, LocalDate endDate);

    @Query("SELECT nr FROM CdrNursingRecord nr WHERE nr.empi = :empi ORDER BY nr.recordDate DESC")
    List<CdrNursingRecord> findLatestByEmpi(@Param("empi") String empi);

    @Query("SELECT COUNT(nr) FROM CdrNursingRecord nr WHERE nr.nursingLevel = :level")
    long countByNursingLevel(@Param("level") String level);

    @Query("SELECT nr.nursingLevel, COUNT(nr) FROM CdrNursingRecord nr GROUP BY nr.nursingLevel")
    List<Object[]> countGroupByNursingLevel();
}
