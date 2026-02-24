package com.health.management.repository;

import com.health.management.entity.OutpatientVisit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface OutpatientVisitRepository extends JpaRepository<OutpatientVisit, Long> {
    
    Optional<OutpatientVisit> findByVisitNo(String visitNo);
    
    List<OutpatientVisit> findByEmpiIdOrderByVisitDateDesc(Long empiId);
    
    List<OutpatientVisit> findByVisitDateBetween(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT v FROM OutpatientVisit v WHERE v.empiId = :empiId ORDER BY v.visitDate DESC")
    List<OutpatientVisit> findByEmpiIdOrderByDateDesc(@Param("empiId") Long empiId);
    
    @Query("SELECT v FROM OutpatientVisit v WHERE v.empiId = :empiId AND v.visitDate BETWEEN :startDate AND :endDate ORDER BY v.visitDate DESC")
    List<OutpatientVisit> findByEmpiIdAndDateRange(@Param("empiId") Long empiId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT COUNT(v) FROM OutpatientVisit v WHERE v.visitDate BETWEEN :startDate AND :endDate")
    Long countByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT v FROM OutpatientVisit v WHERE v.doctorId = :doctorId ORDER BY v.visitDate DESC")
    List<OutpatientVisit> findByDoctorId(@Param("doctorId") Long doctorId);
    
    @Query("SELECT v FROM OutpatientVisit v WHERE v.deptId = :deptId ORDER BY v.visitDate DESC")
    List<OutpatientVisit> findByDeptId(@Param("deptId") Long deptId);
    
    boolean existsByVisitNo(String visitNo);
}
