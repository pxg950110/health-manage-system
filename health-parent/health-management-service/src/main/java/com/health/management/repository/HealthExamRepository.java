package com.health.management.repository;

import com.health.management.entity.HealthExam;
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
    
    List<HealthExam> findByExamDateBetween(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT h FROM HealthExam h WHERE h.patientId = :empiId ORDER BY h.examDate DESC")
    List<HealthExam> findByEmpiIdOrderByExamDateDesc(@Param("empiId") Long empiId);
    
    @Query("SELECT h FROM HealthExam h WHERE h.patientId = :empiId AND h.examDate BETWEEN :startDate AND :endDate ORDER BY h.examDate DESC")
    List<HealthExam> findByEmpiIdAndDateRange(@Param("empiId") Long empiId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT COUNT(h) FROM HealthExam h WHERE h.examDate BETWEEN :startDate AND :endDate")
    Long countByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    boolean existsByExamNo(String examNo);
}
