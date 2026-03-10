package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.HealthExamExamResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HealthExamExamResultRepository extends JpaRepository<HealthExamExamResult, Long> {
    
    List<HealthExamExamResult> findByExamId(Long examId);
    
    List<HealthExamExamResult> findByExamIdAndIsAbnormalTrue(Long examId);
    
    void deleteByExamId(Long examId);
}
