package com.health.management.repository;

import com.health.management.entity.InpatientAdmission;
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
    
    List<InpatientAdmission> findByEmpiIdOrderByAdmissionDateDesc(Long empiId);
    
    @Query("SELECT a FROM InpatientAdmission a WHERE a.empiId = :empiId AND a.status = 'admitted'")
    Optional<InpatientAdmission> findCurrentAdmission(@Param("empiId") Long empiId);
    
    @Query("SELECT a FROM InpatientAdmission a WHERE a.status = :status")
    List<InpatientAdmission> findByStatus(@Param("status") String status);
    
    @Query("SELECT COUNT(a) FROM InpatientAdmission a WHERE a.admissionDate BETWEEN :startDate AND :endDate")
    Long countByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT a FROM InpatientAdmission a WHERE a.deptId = :deptId AND a.status = 'admitted'")
    List<InpatientAdmission> findCurrentByDeptId(@Param("deptId") Long deptId);
    
    boolean existsByAdmissionNo(String admissionNo);
}
