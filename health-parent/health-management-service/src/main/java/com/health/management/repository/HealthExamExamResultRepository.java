package com.health.management.repository;

import com.health.management.entity.HealthExamExamResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthExamExamResultRepository extends JpaRepository<HealthExamExamResult, Long> {
    
    List<HealthExamExamResult> findByExamId(Long examId);
    
    @Query("SELECT r FROM HealthExamExamResult r WHERE r.examId = :examId AND r.isAbnormal = true")
    List<HealthExamExamResult> findAbnormalResultsByExamId(@Param("examId") Long examId);
    
    List<HealthExamExamResult> findByExamIdAndExamItemNameContaining(Long examId, String itemName);
}
