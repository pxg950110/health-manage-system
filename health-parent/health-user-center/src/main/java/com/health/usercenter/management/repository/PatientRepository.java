package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long>, JpaSpecificationExecutor<Patient> {

    boolean existsByPatientNo(String patientNo);

    Optional<Patient> findByPatientNo(String patientNo);

    Optional<Patient> findByIdCard(String idCard);

    Optional<Patient> findByPhone(String phone);

    /**
     * 根据状态查询患者列表（用于合并检测）
     */
    @Query("SELECT p FROM Patient p WHERE p.status = :status")
    List<Patient> findByStatus(@Param("status") String status);

    Page<Patient> findByStatus(String status, Pageable pageable);

    Page<Patient> findByRiskLevel(String riskLevel, Pageable pageable);

    Page<Patient> findByDepartmentId(Long departmentId, Pageable pageable);

    @Query(value = "SELECT * FROM patients WHERE " +
           "(:name IS NULL OR name LIKE CONCAT('%', CAST(:name AS VARCHAR), '%')) AND " +
           "(:patientNo IS NULL OR patient_no LIKE CONCAT('%', CAST(:patientNo AS VARCHAR), '%')) AND " +
           "(:phone IS NULL OR phone LIKE CONCAT('%', CAST(:phone AS VARCHAR), '%')) AND " +
           "(:gender IS NULL OR gender = :gender) AND " +
           "(:status IS NULL OR status = :status) AND " +
           "(:riskLevel IS NULL OR risk_level = :riskLevel)",
           countQuery = "SELECT COUNT(*) FROM patients WHERE " +
           "(:name IS NULL OR name LIKE CONCAT('%', CAST(:name AS VARCHAR), '%')) AND " +
           "(:patientNo IS NULL OR patient_no LIKE CONCAT('%', CAST(:patientNo AS VARCHAR), '%')) AND " +
           "(:phone IS NULL OR phone LIKE CONCAT('%', CAST(:phone AS VARCHAR), '%')) AND " +
           "(:gender IS NULL OR gender = :gender) AND " +
           "(:status IS NULL OR status = :status) AND " +
           "(:riskLevel IS NULL OR risk_level = :riskLevel)",
           nativeQuery = true)
    Page<Patient> searchPatients(
        @Param("name") String name,
        @Param("patientNo") String patientNo,
        @Param("phone") String phone,
        @Param("gender") String gender,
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

