package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.CdrMedicalRecord;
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
 * CDR病案记录Repository
 */
@Repository
public interface CdrMedicalRecordRepository extends JpaRepository<CdrMedicalRecord, Long> {

    Optional<CdrMedicalRecord> findByRecordNo(String recordNo);

    List<CdrMedicalRecord> findByEmpi(String empi);

    List<CdrMedicalRecord> findByVisitId(String visitId);

    Page<CdrMedicalRecord> findByEmpi(String empi, Pageable pageable);

    List<CdrMedicalRecord> findByDeptCode(String deptCode);

    List<CdrMedicalRecord> findByRecordStatus(String recordStatus);

    @Query("SELECT m FROM CdrMedicalRecord m WHERE m.empi = :empi ORDER BY m.admissionDate DESC")
    List<CdrMedicalRecord> findByEmpiOrderByAdmissionDateDesc(@Param("empi") String empi);

    @Query("SELECT m FROM CdrMedicalRecord m WHERE m.admissionDate BETWEEN :startDate AND :endDate")
    List<CdrMedicalRecord> findByAdmissionDateBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(m) FROM CdrMedicalRecord m WHERE m.admissionDate >= :startDate")
    Long countByAdmissionDateAfter(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT m.deptName, COUNT(m) FROM CdrMedicalRecord m GROUP BY m.deptName ORDER BY COUNT(m) DESC")
    List<Object[]> countByDepartment();

    @Query("SELECT m.dischargeCondition, COUNT(m) FROM CdrMedicalRecord m GROUP BY m.dischargeCondition")
    List<Object[]> countByDischargeCondition();

    @Query("SELECT m FROM CdrMedicalRecord m WHERE " +
           "(:empi IS NULL OR m.empi = :empi) AND " +
           "(:deptCode IS NULL OR m.deptCode = :deptCode) AND " +
           "(:recordStatus IS NULL OR m.recordStatus = :recordStatus) AND " +
           "(:startDate IS NULL OR m.admissionDate >= :startDate) AND " +
           "(:endDate IS NULL OR m.admissionDate <= :endDate)")
    Page<CdrMedicalRecord> search(
            @Param("empi") String empi,
            @Param("deptCode") String deptCode,
            @Param("recordStatus") String recordStatus,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
}

