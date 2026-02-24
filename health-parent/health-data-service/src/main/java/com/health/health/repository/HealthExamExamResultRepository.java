package com.health.health.repository;

import com.health.health.entity.HealthExamExamResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HealthExamExamResultRepository extends JpaRepository<HealthExamExamResult, Long> {
    
    List<HealthExamExamResult> findByExamId(Long examId);
    
    List<HealthExamExamResult> findByExamIdAndIsAbnormalTrue(Long examId);
    
    void deleteByExamId(Long examId);
}
