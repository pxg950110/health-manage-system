package com.health.management.repository;

import com.health.management.entity.HealthExam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface HealthExamRepository extends JpaRepository<HealthExam, Long> {
    
    Optional<HealthExam> findByExamNo(String examNo);
    
    List<HealthExam> findByPatientIdOrderByExamDateDesc(Long patientId);
    
    List<HealthExam> findByEmpiOrderByExamDateDesc(String empi);
    
    Page<HealthExam> findByPatientId(Long patientId, Pageable pageable);
    
    Page<HealthExam> findByEmpi(String empi, Pageable pageable);
    
    @Query("SELECT e FROM HealthExam e WHERE " +
           "(:patientId IS NULL OR e.patientId = :patientId) AND " +
           "(:empi IS NULL OR e.empi = :empi) AND " +
           "(:examType IS NULL OR e.examType = :examType) AND " +
           "(:startDate IS NULL OR e.examDate >= :startDate) AND " +
           "(:endDate IS NULL OR e.examDate <= :endDate)")
    Page<HealthExam> findByConditions(
        @Param("patientId") Long patientId,
        @Param("empi") String empi,
        @Param("examType") String examType,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        Pageable pageable
    );
    
    @Query("SELECT COUNT(e) FROM HealthExam e WHERE e.patientId = :patientId")
    Long countByPatientId(@Param("patientId") Long patientId);
    
    @Query("SELECT e FROM HealthExam e WHERE e.patientId = :patientId ORDER BY e.examDate DESC LIMIT 1")
    Optional<HealthExam> findLatestByPatientId(@Param("patientId") Long patientId);
}
