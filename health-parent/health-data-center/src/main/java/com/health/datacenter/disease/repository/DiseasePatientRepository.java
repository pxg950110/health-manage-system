package com.health.datacenter.disease.repository;

import com.health.datacenter.disease.entity.DiseasePatient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 专病患者Repository
 */
@Repository
public interface DiseasePatientRepository extends JpaRepository<DiseasePatient, Long> {

    List<DiseasePatient> findByDiseaseId(Long diseaseId);

    List<DiseasePatient> findByEmpi(String empi);

    List<DiseasePatient> findByPatientId(String patientId);

    List<DiseasePatient> findByStatus(String status);

    Page<DiseasePatient> findByDiseaseId(Long diseaseId, Pageable pageable);

    Optional<DiseasePatient> findByDiseaseIdAndEmpi(Long diseaseId, String empi);

    Optional<DiseasePatient> findByDiseaseIdAndPatientId(Long diseaseId, String patientId);

    boolean existsByDiseaseIdAndEmpi(Long diseaseId, String empi);

    List<DiseasePatient> findByDiseaseIdAndStatus(Long diseaseId, String status);

    List<DiseasePatient> findByEnrollmentDateBetween(LocalDate start, LocalDate end);

    List<DiseasePatient> findByNextFollowUpDateBefore(LocalDate date);

    List<DiseasePatient> findByRiskLevel(String riskLevel);

    @Query("SELECT dp FROM DiseasePatient dp WHERE dp.diseaseId = :diseaseId AND dp.status = 'active' ORDER BY dp.enrollmentDate DESC")
    List<DiseasePatient> findActiveByDiseaseId(@Param("diseaseId") Long diseaseId);

    @Query("SELECT COUNT(dp) FROM DiseasePatient dp WHERE dp.diseaseId = :diseaseId AND dp.status = :status")
    long countByDiseaseIdAndStatus(@Param("diseaseId") Long diseaseId, @Param("status") String status);

    @Query("SELECT dp.status, COUNT(dp) FROM DiseasePatient dp WHERE dp.diseaseId = :diseaseId GROUP BY dp.status")
    List<Object[]> countGroupByStatus(@Param("diseaseId") Long diseaseId);

    @Query("SELECT dp.riskLevel, COUNT(dp) FROM DiseasePatient dp WHERE dp.diseaseId = :diseaseId GROUP BY dp.riskLevel")
    List<Object[]> countGroupByRiskLevel(@Param("diseaseId") Long diseaseId);

    @Modifying
    @Query("UPDATE DiseasePatient dp SET dp.followUpStatus = :status, dp.nextFollowUpDate = :nextDate WHERE dp.id = :id")
    int updateFollowUpStatus(@Param("id") Long id, @Param("status") String status, @Param("nextDate") LocalDate nextDate);

    @Modifying
    @Query("UPDATE DiseasePatient dp SET dp.lastVisitDate = :visitDate WHERE dp.id = :id")
    int updateLastVisitDate(@Param("id") Long id, @Param("visitDate") LocalDate visitDate);
}
