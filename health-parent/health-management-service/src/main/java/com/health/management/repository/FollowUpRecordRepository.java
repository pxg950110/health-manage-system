package com.health.management.repository;

import com.health.management.entity.FollowUpRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FollowUpRecordRepository extends JpaRepository<FollowUpRecord, Long>, JpaSpecificationExecutor<FollowUpRecord> {

    List<FollowUpRecord> findByPatientIdOrderByFollowUpDateDesc(Long patientId);

    Page<FollowUpRecord> findByPatientId(Long patientId, Pageable pageable);

    List<FollowUpRecord> findByChronicRecordIdOrderByFollowUpDateDesc(Long chronicRecordId);

    @Query("SELECT f FROM FollowUpRecord f WHERE " +
           "f.followUpDate BETWEEN :start AND :end " +
           "ORDER BY f.followUpDate DESC")
    List<FollowUpRecord> findByDateRange(
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end
    );

    @Query("SELECT f FROM FollowUpRecord f WHERE " +
           "f.followerId = :followerId " +
           "ORDER BY f.followUpDate DESC")
    List<FollowUpRecord> findByFollowerId(@Param("followerId") Long followerId);

    long countByPatientId(Long patientId);

    @Query("SELECT COUNT(f) FROM FollowUpRecord f WHERE f.status = :status AND f.nextFollowUpDate <= :date")
    long countByStatusAndNextFollowUpDateBefore(@Param("status") String status, @Param("date") LocalDateTime date);
}
