package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.HealthExamLabResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HealthExamLabResultRepository extends JpaRepository<HealthExamLabResult, Long> {
    
    List<HealthExamLabResult> findByExamId(Long examId);
    
    List<HealthExamLabResult> findByExamIdAndIsAbnormalTrue(Long examId);
    
    void deleteByExamId(Long examId);
}
