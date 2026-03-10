package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.CdrSurgeryRecord;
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
 * CDR手术记录Repository
 */
@Repository
public interface CdrSurgeryRecordRepository extends JpaRepository<CdrSurgeryRecord, Long> {

    Optional<CdrSurgeryRecord> findBySurgeryNo(String surgeryNo);

    List<CdrSurgeryRecord> findByEmpi(String empi);

    List<CdrSurgeryRecord> findByVisitId(String visitId);

    Page<CdrSurgeryRecord> findByEmpi(String empi, Pageable pageable);

    List<CdrSurgeryRecord> findBySurgeon(String surgeon);

    List<CdrSurgeryRecord> findByDeptCode(String deptCode);

    List<CdrSurgeryRecord> findBySurgeryNameContaining(String surgeryName);

    @Query("SELECT s FROM CdrSurgeryRecord s WHERE s.empi = :empi ORDER BY s.surgeryDate DESC")
    List<CdrSurgeryRecord> findByEmpiOrderBySurgeryDateDesc(@Param("empi") String empi);

    @Query("SELECT s FROM CdrSurgeryRecord s WHERE s.surgeryDate BETWEEN :startDate AND :endDate")
    List<CdrSurgeryRecord> findBySurgeryDateBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(s) FROM CdrSurgeryRecord s WHERE s.surgeryDate >= :startDate")
    Long countBySurgeryDateAfter(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT s.surgeryName, COUNT(s) FROM CdrSurgeryRecord s GROUP BY s.surgeryName ORDER BY COUNT(s) DESC")
    List<Object[]> countBySurgeryName();

    @Query("SELECT s.surgeon, COUNT(s) FROM CdrSurgeryRecord s GROUP BY s.surgeon ORDER BY COUNT(s) DESC")
    List<Object[]> countBySurgeon();

    @Query("SELECT s.deptName, COUNT(s) FROM CdrSurgeryRecord s GROUP BY s.deptName ORDER BY COUNT(s) DESC")
    List<Object[]> countByDepartment();

    @Query("SELECT s.surgeryOutcome, COUNT(s) FROM CdrSurgeryRecord s GROUP BY s.surgeryOutcome")
    List<Object[]> countByOutcome();

    @Query("SELECT AVG(s.surgeryDuration) FROM CdrSurgeryRecord s WHERE s.surgeryDate >= :startDate")
    Double getAverageDuration(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT s FROM CdrSurgeryRecord s WHERE " +
           "(:empi IS NULL OR s.empi = :empi) AND " +
           "(:surgeon IS NULL OR s.surgeon = :surgeon) AND " +
           "(:surgeryName IS NULL OR s.surgeryName LIKE %:surgeryName%) AND " +
           "(:startDate IS NULL OR s.surgeryDate >= :startDate) AND " +
           "(:endDate IS NULL OR s.surgeryDate <= :endDate)")
    Page<CdrSurgeryRecord> search(
            @Param("empi") String empi,
            @Param("surgeon") String surgeon,
            @Param("surgeryName") String surgeryName,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
}

