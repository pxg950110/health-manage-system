package com.health.management.repository;

import com.health.management.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    boolean existsByPatientNo(String patientNo);

    Optional<Patient> findByPatientNo(String patientNo);

    Optional<Patient> findByIdCard(String idCard);

    Page<Patient> findByStatus(String status, Pageable pageable);

    Page<Patient> findByRiskLevel(String riskLevel, Pageable pageable);

    Page<Patient> findByDepartmentId(Long departmentId, Pageable pageable);

    @Query("SELECT p FROM Patient p WHERE " +
           "(:name IS NULL OR LOWER(p.name) LIKE LOWER('%' || CAST(:name AS text) || '%')) AND " +
           "(:patientNo IS NULL OR p.patientNo LIKE '%' || CAST(:patientNo AS text) || '%') AND " +
           "(:phone IS NULL OR p.phone LIKE '%' || CAST(:phone AS text) || '%') AND " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:riskLevel IS NULL OR p.riskLevel = :riskLevel)")
    Page<Patient> searchPatients(
        @Param("name") String name,
        @Param("patientNo") String patientNo,
        @Param("phone") String phone,
        @Param("status") String status,
        @Param("riskLevel") String riskLevel,
        Pageable pageable
    );

    @Query("SELECT COUNT(p) FROM Patient p WHERE p.status = :status")
    long countByStatus(@Param("status") String status);

    @Query("SELECT COUNT(p) FROM Patient p WHERE p.riskLevel = :riskLevel")
    long countByRiskLevel(@Param("riskLevel") String riskLevel);

    @Query("SELECT COUNT(p) FROM Patient p WHERE p.gender = :gender")
    long countByGender(@Param("gender") String gender);

    @Query("SELECT p FROM Patient p WHERE p.createdAt >= :createdAt")
    List<Patient> findByCreatedAtAfter(@Param("createdAt") LocalDateTime createdAt);

    List<Patient> findByPrimaryDoctorId(Long doctorId);

    List<Patient> findByPrimaryNurseId(Long nurseId);

    @Query("SELECT p FROM Patient p WHERE p.riskLevel IN ('high', 'critical') ORDER BY p.updatedAt DESC")
    List<Patient> findHighRiskPatientsNeedingAttention();

    @Query("SELECT COUNT(p) FROM Patient p WHERE p.riskLevel = :riskLevel AND p.updatedAt < :updatedAt")
    long countByRiskLevelAndUpdatedAtBefore(@Param("riskLevel") String riskLevel, @Param("updatedAt") LocalDateTime updatedAt);
}
