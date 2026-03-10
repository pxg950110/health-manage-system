package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.ChronicDiseaseRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ChronicDiseaseRecordRepository extends JpaRepository<ChronicDiseaseRecord, Long>, JpaSpecificationExecutor<ChronicDiseaseRecord> {

    List<ChronicDiseaseRecord> findByPatientId(Long patientId);

    Page<ChronicDiseaseRecord> findByPatientId(Long patientId, Pageable pageable);

    List<ChronicDiseaseRecord> findByDiseaseTypeId(Long diseaseTypeId);

    List<ChronicDiseaseRecord> findByStatus(String status);

    @Query("SELECT c FROM ChronicDiseaseRecord c WHERE " +
           "c.patientId = :patientId AND c.status = :status")
    List<ChronicDiseaseRecord> findByPatientIdAndStatus(
        @Param("patientId") Long patientId,
        @Param("status") String status
    );

    @Query("SELECT c FROM ChronicDiseaseRecord c WHERE c.nextFollowUp BETWEEN :start AND :end")
    List<ChronicDiseaseRecord> findUpcomingFollowUps(
        @Param("start") LocalDate start,
        @Param("end") LocalDate end
    );

    @Query("SELECT COUNT(c) FROM ChronicDiseaseRecord c WHERE c.status = :status")
    long countByStatus(@Param("status") String status);

    @Query("SELECT COUNT(DISTINCT c.patientId) FROM ChronicDiseaseRecord c WHERE c.status = 'active'")
    long countDistinctActivePatients();

    @Query("SELECT COUNT(c) FROM ChronicDiseaseRecord c WHERE c.diseaseName = :diseaseName AND c.status = :status")
    long countByDiseaseNameAndStatus(@Param("diseaseName") String diseaseName, @Param("status") String status);

    @Query("SELECT COUNT(c) FROM ChronicDiseaseRecord c WHERE c.status = :status AND c.nextFollowUp <= :date")
    long countByStatusAndNextFollowUpBefore(@Param("status") String status, @Param("date") LocalDate date);
}

