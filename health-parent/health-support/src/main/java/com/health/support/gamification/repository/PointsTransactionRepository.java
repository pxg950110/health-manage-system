package com.health.support.gamification.repository;

import com.health.support.gamification.entity.PointsTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 积分交易记录Repository
 */
@Repository
public interface PointsTransactionRepository extends JpaRepository<PointsTransaction, Long> {

    /**
     * 查找用户的交易记录
     */
    List<PointsTransaction> findByPatientIdOrderByCreatedAtDesc(Long patientId);

    /**
     * 查找用户指定类型的交易记录
     */
    List<PointsTransaction> findByPatientIdAndTransactionTypeOrderByCreatedAtDesc(
            Long patientId,
            PointsTransaction.TransactionType transactionType
    );

    /**
     * 查找用户在指定时间范围内的交易记录
     */
    @Query("SELECT pt FROM PointsTransaction pt WHERE pt.patientId = :patientId AND pt.createdAt BETWEEN :startTime AND :endTime ORDER BY pt.createdAt DESC")
    List<PointsTransaction> findByPatientIdAndDateRange(
            @Param("patientId") Long patientId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
}
