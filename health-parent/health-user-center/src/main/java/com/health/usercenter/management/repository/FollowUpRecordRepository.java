package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.FollowUpRecord;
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

    // 注释掉此方法，因为 followerId 是 @Transient 字段
    // @Query("SELECT f FROM FollowUpRecord f WHERE " +
    //        "f.followerId = :followerId " +
    //        "ORDER BY f.followUpDate DESC")
    // List<FollowUpRecord> findByFollowerId(@Param("followerId") Long followerId);

    long countByPatientId(Long patientId);

    // 注释掉此方法，因为 status 和 nextFollowUpDate 是 @Transient 字段
    // @Query("SELECT COUNT(f) FROM FollowUpRecord f WHERE f.status = :status AND f.nextFollowUpDate <= :date")
    // long countByStatusAndNextFollowUpDateBefore(@Param("status") String status, @Param("date") LocalDateTime date);
    
    // 替代方案：按随访日期统计
    long countByFollowUpDateBefore(LocalDateTime date);
}

