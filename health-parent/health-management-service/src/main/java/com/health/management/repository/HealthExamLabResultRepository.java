package com.health.management.repository;

import com.health.management.entity.HealthExamLabResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthExamLabResultRepository extends JpaRepository<HealthExamLabResult, Long> {
    
    List<HealthExamLabResult> findByExamId(Long examId);
    
    @Query("SELECT r FROM HealthExamLabResult r WHERE r.examId = :examId AND r.isAbnormal = true")
    List<HealthExamLabResult> findAbnormalResultsByExamId(@Param("examId") Long examId);
    
    @Query("SELECT r FROM HealthExamLabResult r WHERE r.examId = :examId AND r.labCategory = :category")
    List<HealthExamLabResult> findByExamIdAndCategory(@Param("examId") Long examId, @Param("category") String category);
}
