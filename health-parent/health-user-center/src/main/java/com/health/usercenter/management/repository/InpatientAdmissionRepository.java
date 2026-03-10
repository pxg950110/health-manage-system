package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.InpatientAdmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InpatientAdmissionRepository extends JpaRepository<InpatientAdmission, Long> {
    
    Optional<InpatientAdmission> findByAdmissionNo(String admissionNo);
    
    @Query("SELECT a FROM InpatientAdmission a WHERE a.patientId = :empiId ORDER BY a.admissionDate DESC")
    List<InpatientAdmission> findByEmpiIdOrderByAdmissionDateDesc(@Param("empiId") Long empiId);
    
    @Query("SELECT a FROM InpatientAdmission a WHERE a.patientId = :empiId AND a.status = 'admitted'")
    Optional<InpatientAdmission> findCurrentAdmission(@Param("empiId") Long empiId);
    
    @Query("SELECT a FROM InpatientAdmission a WHERE a.status = :status")
    List<InpatientAdmission> findByStatus(@Param("status") String status);
    
    @Query("SELECT COUNT(a) FROM InpatientAdmission a WHERE a.admissionDate BETWEEN :startDate AND :endDate")
    Long countByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT a FROM InpatientAdmission a WHERE a.deptCode = :deptCode AND a.status = 'admitted'")
    List<InpatientAdmission> findCurrentByDeptCode(@Param("deptCode") String deptCode);
    
    boolean existsByAdmissionNo(String admissionNo);
}

